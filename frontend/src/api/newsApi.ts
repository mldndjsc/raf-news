import _axios from './axiosInstance';
import type {News, PageResponse} from '../types';

export const getLatestNews = async (): Promise<News[]> => {
    const response = await _axios.get<News[]>('/api/news/latest');
    return response.data;
};

export const getMostReadNews = async (): Promise<News[]> => {
    const response = await _axios.get<News[]>('/api/news/most-read');
    return response.data;
};

export const getMostReactedNews = async (): Promise<News[]> => {
    const response = await _axios.get<News[]>('/api/news/most-reacted');
    return response.data;
};

export const getNewsByPage = async (page: number): Promise<PageResponse<News>> => {
    const response = await _axios.get<PageResponse<News>>(`/api/news?page=${page}`);
    return response.data;
};

export const getNewsById = async (id: number): Promise<News> => {
    const response = await _axios.get<News>(`/api/news/${id}`);
    return response.data;
};

export const searchNews = async (query: string): Promise<News[]> => {
    const response = await _axios.get<News[]>(`/api/news/search?query=${query}`);
    return response.data;
};

export const getNewsByCategory = async (categoryId: number): Promise<News[]> => {
    const response = await _axios.get<News[]>(`/api/news/by-category/${categoryId}`);
    return response.data;
};

export const getNewsByTag = async (tagId: number): Promise<News[]> => {
    const response = await _axios.get<News[]>(`/api/news/by-tag/${tagId}`);
    return response.data;
};