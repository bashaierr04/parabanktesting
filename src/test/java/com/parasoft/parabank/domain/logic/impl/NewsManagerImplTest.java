package com.parasoft.parabank.domain.logic.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import com.parasoft.parabank.dao.NewsDao;
import com.parasoft.parabank.domain.News;

public class NewsManagerImplTest {

    private News newsOn(final Date date, final int id) {
        final News n = new News();
        n.setId(id);
        n.setDate(date);
        return n;
    }

    @Test
    public void getLatestNewsGroupsNewsOfLatestDate() {
        final NewsDao dao = mock(NewsDao.class);
        final Date latest = new Date(1000000L);

        when(dao.getLatestNewsDate()).thenReturn(latest);
        when(dao.getNewsForDate(latest))
                .thenReturn(List.of(newsOn(latest, 1), newsOn(latest, 2)));

        final Map<Date, List<News>> result =
                new NewsManagerImpl(dao).getLatestNews();

        assertEquals(1, result.size());
        assertEquals(2, result.get(latest).size());
    }

    @Test
    public void getNewsGroupsNewsByDate() {
        final NewsDao dao = mock(NewsDao.class);
        final Date d1 = new Date(1000000L);
        final Date d2 = new Date(2000000L);

        when(dao.getNews()).thenReturn(
                List.of(newsOn(d1, 1), newsOn(d2, 2), newsOn(d1, 3)));

        final Map<Date, List<News>> result =
                new NewsManagerImpl(dao).getNews();

        assertEquals(2, result.size());
        assertEquals(2, result.get(d1).size());
        assertEquals(1, result.get(d2).size());
    }

    @Test
    public void getLatestNewsUsesLatestDateFromDao() {
        final NewsDao dao = mock(NewsDao.class);
        final Date latest = new Date(3000000L);

        when(dao.getLatestNewsDate()).thenReturn(latest);
        when(dao.getNewsForDate(latest)).thenReturn(List.of());

        new NewsManagerImpl(dao).getLatestNews();

        verify(dao).getLatestNewsDate();
        verify(dao).getNewsForDate(latest);
    }

    @Test
    public void getNewsReturnsEmptyMapWhenDaoReturnsEmptyList() {
        final NewsDao dao = mock(NewsDao.class);

        when(dao.getNews()).thenReturn(List.of());

        final Map<Date, List<News>> result =
                new NewsManagerImpl(dao).getNews();

        assertTrue(result.isEmpty());
        verify(dao).getNews();
    }
}
