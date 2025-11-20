import axios, { AxiosInstance, AxiosResponse } from 'axios';
import { BlogPost, User, UserInteraction, Follow, ApiResponse } from '../types';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080';

class ApiService {
  private api: AxiosInstance;

  constructor() {
    this.api = axios.create({
      baseURL: API_BASE_URL,
      headers: {
        'Content-Type': 'application/json',
      },
    });

    // Add request interceptor to include auth token
    this.api.interceptors.request.use((config) => {
      const token = localStorage.getItem('token');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
      return config;
    });

    // Add response interceptor for error handling
    this.api.interceptors.response.use(
      (response) => response,
      (error) => {
        if (error.response?.status === 401) {
          localStorage.removeItem('token');
          localStorage.removeItem('user');
          window.location.href = '/login';
        }
        return Promise.reject(error);
      }
    );
  }

  // Auth endpoints
  async login(email: string, password: string): Promise<{ token: string; user: User }> {
    const response: AxiosResponse<ApiResponse<{ token: string; user: User }>> = 
      await this.api.post('/api/v1/auth/login', { email, password });
    return response.data.data;
  }

  async register(username: string, email: string, password: string): Promise<{ token: string; user: User }> {
    const response: AxiosResponse<ApiResponse<{ token: string; user: User }>> = 
      await this.api.post('/api/v1/auth/register', { username, email, password });
    return response.data.data;
  }

  // Blog endpoints
  async getBlogs(page: number = 0, size: number = 10): Promise<BlogPost[]> {
    const response: AxiosResponse<ApiResponse<BlogPost[]>> = 
      await this.api.get(`/api/v1/blog/posts?page=${page}&size=${size}`);
    return response.data.data;
  }

  async getBlogById(id: string): Promise<BlogPost> {
    const response: AxiosResponse<ApiResponse<BlogPost>> = 
      await this.api.get(`/api/v1/blog/posts/${id}`);
    return response.data.data;
  }

  async getTrendingBlogs(): Promise<BlogPost[]> {
    const response: AxiosResponse<ApiResponse<BlogPost[]>> = 
      await this.api.get('/api/v1/blog/trending');
    return response.data.data;
  }

  async getBlogsByCategory(category: string): Promise<BlogPost[]> {
    const response: AxiosResponse<ApiResponse<BlogPost[]>> =
      await this.api.get(`/api/v1/blog/category/${category}`);
    return response.data.data;
  }

  async createBlogPost(postData: {
    authorId: string;
    title: string;
    content: string;
    excerpt?: string;
    coverImageUrl?: string;
    tags?: string[];
    category?: string;
    isPremium?: boolean;
    publishImmediately?: boolean;
  }): Promise<BlogPost> {
    const response: AxiosResponse<ApiResponse<BlogPost>> =
      await this.api.post('/api/v1/blog/posts', postData);
    return response.data.data;
  }

  async updateBlogPost(postId: string, authorId: string, postData: {
    title?: string;
    content?: string;
    excerpt?: string;
    coverImageUrl?: string;
    tags?: string[];
    category?: string;
    isPremium?: boolean;
    status?: string;
  }): Promise<BlogPost> {
    const response: AxiosResponse<ApiResponse<BlogPost>> =
      await this.api.put(`/api/v1/blog/posts/${postId}?authorId=${authorId}`, postData);
    return response.data.data;
  }

  async deleteBlogPost(postId: string, authorId: string): Promise<void> {
    await this.api.delete(`/api/v1/blog/posts/${postId}?authorId=${authorId}`);
  }

  async clapPost(postId: string): Promise<void> {
    await this.api.post(`/api/v1/blog/posts/${postId}/clap`);
  }

  async bookmarkPost(postId: string): Promise<void> {
    await this.api.post(`/api/v1/blog/posts/${postId}/bookmark`);
  }

  async removeBookmark(postId: string): Promise<void> {
    await this.api.delete(`/api/v1/blog/posts/${postId}/bookmark`);
  }

  async recordView(postId: string): Promise<void> {
    await this.api.post(`/api/v1/blog/posts/${postId}/view`);
  }

  // User endpoints
  async getUserProfile(userId: string): Promise<User> {
    const response: AxiosResponse<ApiResponse<User>> = 
      await this.api.get(`/api/v1/auth/users/${userId}`);
    return response.data.data;
  }

  async followUser(userId: string): Promise<void> {
    await this.api.post(`/api/v1/sub/follow/${userId}`);
  }

  async unfollowUser(userId: string): Promise<void> {
    await this.api.delete(`/api/v1/sub/follow/${userId}`);
  }

  async getFollowers(userId: string): Promise<User[]> {
    const response: AxiosResponse<ApiResponse<User[]>> = 
      await this.api.get(`/api/v1/sub/followers/${userId}`);
    return response.data.data;
  }

  async getFollowing(userId: string): Promise<User[]> {
    const response: AxiosResponse<ApiResponse<User[]>> = 
      await this.api.get(`/api/v1/sub/following/${userId}`);
    return response.data.data;
  }

  // S3 Processing endpoints
  async triggerS3Processing(): Promise<void> {
    await this.api.post('/api/v1/blog/process-s3');
  }

  async getProcessingStatus(): Promise<{ status: string; processedCount: number }> {
    const response: AxiosResponse<ApiResponse<{ status: string; processedCount: number }>> = 
      await this.api.get('/api/v1/blog/processing-status');
    return response.data.data;
  }
}

export default new ApiService();
