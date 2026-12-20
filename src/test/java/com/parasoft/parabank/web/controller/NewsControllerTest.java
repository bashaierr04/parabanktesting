package com.parasoft.parabank.web.controller;
import com.parasoft.parabank.util.Constants;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import org.springframework.ui.Model;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.parasoft.parabank.domain.News;
import com.parasoft.parabank.domain.logic.impl.NewsManagerImpl;

@RunWith(MockitoJUnitRunner.class)
public class NewsControllerTest {

    @Mock
    private NewsManagerImpl newsManager;

    @InjectMocks
    private NewsController newsController;

    private News createNews(int id, Date date) {
        News news = new News();
        news.setId(id);
        news.setDate(date);
        return news;
    }

    @Test
    public void testGetRecentWhenNoNewsExist() throws Exception {
        when(newsManager.getLatestNews()).thenReturn(new LinkedHashMap<>());

        ResponseEntity<List<News>> response = newsController.getRecent(5);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    public void testGetRecentWhenAllNewsListsAreEmpty() throws Exception {
        Map<Date, List<News>> newsMap = new LinkedHashMap<>();
        newsMap.put(new Date(1000), new ArrayList<News>());
        newsMap.put(new Date(2000), new ArrayList<News>());

        when(newsManager.getLatestNews()).thenReturn(newsMap);

        ResponseEntity<List<News>> response = newsController.getRecent(5);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    public void testGetRecentSortsNewsByDateDescending() throws Exception {
        News oldNews = createNews(1, new Date(1000));
        News newNews = createNews(2, new Date(3000));
        News middleNews = createNews(3, new Date(2000));

        List<News> newsList = new ArrayList<>();
        newsList.add(oldNews);
        newsList.add(newNews);
        newsList.add(middleNews);

        Map<Date, List<News>> newsMap = new LinkedHashMap<>();
        newsMap.put(new Date(1000), newsList);

        when(newsManager.getLatestNews()).thenReturn(newsMap);

        ResponseEntity<List<News>> response = newsController.getRecent(3);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().size());
        assertEquals(2, response.getBody().get(0).getId());
        assertEquals(3, response.getBody().get(1).getId());
        assertEquals(1, response.getBody().get(2).getId());
    }

    @Test
    public void testGetRecentLimitsNumberOfNews() throws Exception {
        List<News> newsList = new ArrayList<>();
        newsList.add(createNews(1, new Date(1000)));
        newsList.add(createNews(2, new Date(2000)));
        newsList.add(createNews(3, new Date(3000)));

        Map<Date, List<News>> newsMap = new LinkedHashMap<>();
        newsMap.put(new Date(1000), newsList);

        when(newsManager.getLatestNews()).thenReturn(newsMap);

        ResponseEntity<List<News>> response = newsController.getRecent(2);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(3, response.getBody().get(0).getId());
        assertEquals(2, response.getBody().get(1).getId());
    }

    @Test
    public void testGetRecentWhenRequestedCountIsGreaterThanNewsSize()
            throws Exception {
        List<News> newsList = new ArrayList<>();
        newsList.add(createNews(1, new Date(1000)));
        newsList.add(createNews(2, new Date(2000)));

        Map<Date, List<News>> newsMap = new LinkedHashMap<>();
        newsMap.put(new Date(1000), newsList);

        when(newsManager.getLatestNews()).thenReturn(newsMap);

        ResponseEntity<List<News>> response = newsController.getRecent(5);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
    } 
        

    @Test
    public void testHandleRequest() throws Exception {
        Model model = new ExtendedModelMap();

        Map<Date, List<News>> newsMap = new LinkedHashMap<>();
        List<News> newsList = new ArrayList<>();
        newsList.add(createNews(1, new Date(1000)));

        newsMap.put(new Date(1000), newsList);

        when(newsManager.getNews()).thenReturn(newsMap);

        ModelAndView result = newsController.handleRequest(model);

        verify(newsManager).getNews();

        assertNotNull(result);
        assertEquals(Constants.NEWS, result.getViewName());
        assertEquals(newsMap, model.getAttribute(Constants.NEWS));
    }
    
     

}

