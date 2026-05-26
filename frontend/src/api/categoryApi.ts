import _axios from './axiosInstance';
import type {Category} from '../types';

export const getAllCategories = async (): Promise<Category[]> => {
    const response = await _axios.get<Category[]>('/api/categories');
    return response.data;
};