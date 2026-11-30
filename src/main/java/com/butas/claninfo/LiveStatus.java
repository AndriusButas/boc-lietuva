package com.butas.claninfo;

import com.google.gson.Gson;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Value;
import okhttp3.HttpUrl;

/**
 * A live stream that is currently running, read from a YouTube channel's /live page.
 */
@Value
class LiveStatus
{
	private static final Pattern VIDEO_ID = Pattern.compile(
		"\"currentVideoEndpoint\":\\{.{0,400}?\"videoId\":\"([\\w-]{11})\"");
	private static final Pattern TITLE = Pattern.compile(
		"\"videoPrimaryInfoRenderer\":\\{\"title\":\\{\"runs\":\\[\\{\"text\":\"((?:[^\"\\\\]|\\\\.)*)\"");

	String videoId;
	String title;

	private static final Pattern HANDLE = Pattern.compile("@[A-Za-z0-9._-]{3,30}");
	private static final Pattern CHANNEL_ID = Pattern.compile("UC[A-Za-z0-9_-]{22}");

	/**
	 * Builds the /live address that the stream check requests. The channel link comes from the
	 * remote clan.json, so it is never requested as-is: only a YouTube handle (@name) or channel ID
	 * is taken from it, and the request always goes to the fixed host www.youtube.com.
	 *
	 * @return the address to check, or null if the link is not a YouTube channel link
	 */
	static HttpUrl liveCheckUrl(String channelUrl)
	{
		HttpUrl parsed = channelUrl == null ? null : HttpUrl.parse(channelUrl.trim());
		if (parsed == null)
		{
			return null;
		}

		String host = parsed.host().toLowerCase();
		if (!host.equals("youtube.com") && !host.equals("www.youtube.com") && !host.equals("m.youtube.com"))
		{
			return null;
		}

		List<String> path = parsed.pathSegments();
		HttpUrl.Builder url = new HttpUrl.Builder().scheme("https").host("www.youtube.com");
		if (!path.isEmpty() && HANDLE.matcher(path.get(0)).matches())
		{
			url.addPathSegment(path.get(0));
		}
		else if (path.size() >= 2 && path.get(0).equals("channel") && CHANNEL_ID.matcher(path.get(1)).matches())
		{
			url.addPathSegment("channel").addPathSegment(path.get(1));
		}
		else
		{
			return null;
		}
		return url.addPathSegment("live").build();
	}

	String watchUrl()
	{
		return "https://www.youtube.com/watch?v=" + videoId;
	}

	/**
	 * Reads the HTML of https://www.youtube.com/@channel/live.
	 * When the channel is live, YouTube serves the live video's watch page there;
	 * otherwise it serves the channel page (or an "upcoming" page for scheduled streams).
	 *
	 * @return the live stream, or null if the channel is not live right now
	 */
	static LiveStatus parse(String html, Gson gson)
	{
		if (html == null
			|| !html.contains("\"isLive\":true")
			|| html.contains("\"upcomingEventData\""))
		{
			return null;
		}

		Matcher id = VIDEO_ID.matcher(html);
		if (!id.find())
		{
			return null;
		}

		String title = "";
		Matcher t = TITLE.matcher(html);
		if (t.find())
		{
			try
			{
				// The title is a JSON string literal: let Gson decode escapes like &
				title = gson.fromJson("\"" + t.group(1) + "\"", String.class);
			}
			catch (RuntimeException e)
			{
				title = t.group(1);
			}
		}

		return new LiveStatus(id.group(1), title);
	}
}
