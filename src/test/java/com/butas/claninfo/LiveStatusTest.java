package com.butas.claninfo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class LiveStatusTest
{
	@Test
	public void buildsLiveUrlOnFixedHost()
	{
		assertEquals("https://www.youtube.com/@PlikaMamyte/live",
			LiveStatus.liveCheckUrl("https://www.youtube.com/@PlikaMamyte").toString());
		assertEquals("https://www.youtube.com/@PlikaMamyte/live",
			LiveStatus.liveCheckUrl("http://youtube.com/@PlikaMamyte/videos?x=1").toString());
		assertEquals("https://www.youtube.com/channel/UCabcdefghijklmnopqrstuv/live",
			LiveStatus.liveCheckUrl("https://m.youtube.com/channel/UCabcdefghijklmnopqrstuv").toString());
	}

	@Test
	public void rejectsOtherLinks()
	{
		assertNull(LiveStatus.liveCheckUrl("https://evil.example.com/@PlikaMamyte"));
		assertNull(LiveStatus.liveCheckUrl("https://youtube.com.evil.example/@PlikaMamyte"));
		assertNull(LiveStatus.liveCheckUrl("https://www.youtube.com/redirect?q=https://evil.example"));
		assertNull(LiveStatus.liveCheckUrl("https://www.youtube.com/@a/../../x"));
		assertNull(LiveStatus.liveCheckUrl("not a url"));
		assertNull(LiveStatus.liveCheckUrl(null));
	}
}
