export interface User {
  id: string;
  username: string;
  email: string;
  bio?: string;
  profileImageUrl?: string;
  followersCount: number;
  isPremium: boolean;
  createdAt: string;
  lastActive: string;
}

export interface BlogPost {
  postId: string;
  authorId: string;
  author: User;
  title: string;
  content: string;
  excerpt: string;
  tags: string[];
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED';
  publishedAt?: string;
  createdAt: string;
  updatedAt: string;
  claps: number;
  views: number;
  bookmarkedBy: string[];
  category: string;
  featuredImageUrl?: string;
}

export interface UserInteraction {
  userId: string;
  postId: string;
  isClapped: boolean;
  clapsCount: number;
  isBookmarked: boolean;
  isRead: boolean;
  lastReadAt?: string;
}

export interface Follow {
  followerId: string;
  followingId: string;
  followedAt: string;
}

export interface AuthContextType {
  user: User | null;
  token: string | null;
  login: (email: string, password: string) => Promise<void>;
  register: (username: string, email: string, password: string) => Promise<void>;
  logout: () => void;
  isAuthenticated: boolean;
}

export interface ApiResponse<T> {
  data: T;
  message: string;
  success: boolean;
}
