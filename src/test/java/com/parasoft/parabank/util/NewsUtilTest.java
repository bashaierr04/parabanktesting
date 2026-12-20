
package com.parasoft.parabank.util;
import com.parasoft.parabank.domain.util.NewsUtil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import com.parasoft.parabank.domain.News;

public class NewsUtilTest {

    private News createNews(final int id, final Date date) {
        final News news = new News();
        news.setId(id);
        news.setDate(date);
        return news;
    }

    @Test
    public void createNewsMapReturnsEmptyMapWhenListIsEmpty() {
        final Map<Date, List<News>> result =
                NewsUtil.createNewsMap(List.of());

        assertTrue(result.isEmpty());
    }

    @Test
    public void createNewsMapGroupsNewsWithSameDate() {
        final Date date = new Date(1000000L);

        final News news1 = createNews(1, date);
        final News news2 = createNews(2, date);

        final Map<Date, List<News>> result =
                NewsUtil.createNewsMap(List.of(news1, news2));

        assertEquals(1, result.size());
        assertEquals(2, result.get(date).size());
    }

    @Test
    public void createNewsMapSeparatesNewsWithDifferentDates() {
        final Date date1 = new Date(1000000L);
        final Date date2 = new Date(2000000L);

        final News news1 = createNews(1, date1);
        final News news2 = createNews(2, date2);

        final Map<Date, List<News>> result =
                NewsUtil.createNewsMap(List.of(news1, news2));

        assertEquals(2, result.size());
        assertEquals(1, result.get(date1).size());
        assertEquals(1, result.get(date2).size());
    }

    @Test
    public void createNewsMapPreservesOrderOfNewsWithSameDate() {
        final Date date = new Date(1000000L);

        final News news1 = createNews(1, date);
        final News news2 = createNews(2, date);
        final News news3 = createNews(3, date);

        final Map<Date, List<News>> result =
                NewsUtil.createNewsMap(List.of(news1, news2, news3));

        assertEquals(1, result.size());
        assertEquals(1, result.get(date).get(0).getId());
        assertEquals(2, result.get(date).get(1).getId());
        assertEquals(3, result.get(date).get(2).getId());
    }

    @Test
    public void createNewsMapVarargsGroupsNewsCorrectly() {
        final Date date1 = new Date(1000000L);
        final Date date2 = new Date(2000000L);

        final Map<Date, List<News>> result =
                NewsUtil.createNewsMap(
                        createNews(1, date1),
                        createNews(2, date2));

        assertEquals(2, result.size());
        assertEquals(1, result.get(date1).size());
        assertEquals(1, result.get(date2).size());
    }
}

