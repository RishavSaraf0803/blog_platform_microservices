import React, { useState, useEffect } from 'react';
import {
  Container,
  Typography,
  Box,
  Button,
  Chip,
  CircularProgress,
  Alert,
  Avatar,
  Divider,
} from '@mui/material';
import { ThumbUp, BookmarkBorder, Visibility, Share } from '@mui/icons-material';
import { useParams, useNavigate } from 'react-router-dom';
import { BlogPost } from '../types';
import apiService from '../services/api';

const BlogDetail: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [blog, setBlog] = useState<BlogPost | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [isClapped, setIsClapped] = useState(false);
  const [isBookmarked, setIsBookmarked] = useState(false);

  useEffect(() => {
    if (id) {
      fetchBlog();
    }
  }, [id]);

  const fetchBlog = async () => {
    try {
      setLoading(true);
      const blogData = await apiService.getBlogById(id!);
      setBlog(blogData);
      
      // Record view
      await apiService.recordView(id!);
    } catch (err) {
      setError('Failed to fetch blog');
      console.error('Error fetching blog:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleClap = async () => {
    if (!blog) return;
    
    try {
      await apiService.clapPost(blog.postId);
      setIsClapped(!isClapped);
      setBlog(prev => prev ? { ...prev, claps: prev.claps + (isClapped ? -1 : 1) } : null);
    } catch (err) {
      console.error('Error clapping:', err);
    }
  };

  const handleBookmark = async () => {
    if (!blog) return;
    
    try {
      if (isBookmarked) {
        await apiService.removeBookmark(blog.postId);
      } else {
        await apiService.bookmarkPost(blog.postId);
      }
      setIsBookmarked(!isBookmarked);
    } catch (err) {
      console.error('Error bookmarking:', err);
    }
  };

  const handleShare = () => {
    if (navigator.share) {
      navigator.share({
        title: blog?.title,
        text: blog?.excerpt,
        url: window.location.href,
      });
    } else {
      navigator.clipboard.writeText(window.location.href);
      alert('Link copied to clipboard!');
    }
  };

  if (loading) {
    return (
      <Container maxWidth="md" sx={{ mt: 4, textAlign: 'center' }}>
        <CircularProgress />
      </Container>
    );
  }

  if (error || !blog) {
    return (
      <Container maxWidth="md" sx={{ mt: 4 }}>
        <Alert severity="error">{error || 'Blog not found'}</Alert>
        <Button onClick={() => navigate('/blogs')} sx={{ mt: 2 }}>
          Back to Blogs
        </Button>
      </Container>
    );
  }

  return (
    <Container maxWidth="md" sx={{ mt: 4 }}>
      {/* Header */}
      <Box sx={{ mb: 4 }}>
        <Typography variant="h3" component="h1" gutterBottom>
          {blog.title}
        </Typography>
        
        <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
          <Avatar sx={{ mr: 2 }}>
            {blog.author?.username?.charAt(0).toUpperCase()}
          </Avatar>
          <Box>
            <Typography variant="subtitle1">
              {blog.author?.username || 'Anonymous'}
            </Typography>
            <Typography variant="body2" color="text.secondary">
              {new Date(blog.publishedAt || blog.createdAt).toLocaleDateString()}
            </Typography>
          </Box>
        </Box>

        <Box sx={{ display: 'flex', gap: 1, mb: 3 }}>
          {blog.tags.map((tag) => (
            <Chip key={tag} label={tag} size="small" />
          ))}
        </Box>

        {/* Actions */}
        <Box sx={{ display: 'flex', gap: 2, mb: 3 }}>
          <Button
            variant={isClapped ? "contained" : "outlined"}
            startIcon={<ThumbUp />}
            onClick={handleClap}
          >
            {blog.claps} Claps
          </Button>
          <Button
            variant={isBookmarked ? "contained" : "outlined"}
            startIcon={<BookmarkBorder />}
            onClick={handleBookmark}
          >
            {isBookmarked ? 'Bookmarked' : 'Bookmark'}
          </Button>
          <Button
            variant="outlined"
            startIcon={<Share />}
            onClick={handleShare}
          >
            Share
          </Button>
        </Box>

        <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
          <Box sx={{ display: 'flex', alignItems: 'center' }}>
            <Visibility sx={{ mr: 0.5, fontSize: 16 }} />
            <Typography variant="body2">{blog.views} views</Typography>
          </Box>
          <Typography variant="body2" color="text.secondary">
            {blog.readingTime || 5} min read
          </Typography>
        </Box>
      </Box>

      <Divider sx={{ mb: 4 }} />

      {/* Featured Image */}
      {blog.featuredImageUrl && (
        <Box sx={{ mb: 4 }}>
          <img
            src={blog.featuredImageUrl}
            alt={blog.title}
            style={{
              width: '100%',
              height: '400px',
              objectFit: 'cover',
              borderRadius: '8px',
            }}
          />
        </Box>
      )}

      {/* Content */}
      <Box
        sx={{
          '& h1, & h2, & h3, & h4, & h5, & h6': {
            marginTop: 3,
            marginBottom: 2,
          },
          '& p': {
            marginBottom: 2,
            lineHeight: 1.7,
          },
          '& img': {
            maxWidth: '100%',
            height: 'auto',
            borderRadius: '4px',
          },
          '& blockquote': {
            borderLeft: '4px solid #1976d2',
            paddingLeft: 2,
            marginLeft: 0,
            fontStyle: 'italic',
            backgroundColor: '#f5f5f5',
            padding: 2,
            borderRadius: '4px',
          },
          '& code': {
            backgroundColor: '#f5f5f5',
            padding: '2px 4px',
            borderRadius: '3px',
            fontFamily: 'monospace',
          },
          '& pre': {
            backgroundColor: '#f5f5f5',
            padding: 2,
            borderRadius: '4px',
            overflow: 'auto',
          },
        }}
        dangerouslySetInnerHTML={{ __html: blog.content }}
      />

      <Divider sx={{ my: 4 }} />

      {/* Footer Actions */}
      <Box sx={{ display: 'flex', justifyContent: 'center', gap: 2 }}>
        <Button
          variant={isClapped ? "contained" : "outlined"}
          startIcon={<ThumbUp />}
          onClick={handleClap}
          size="large"
        >
          {blog.claps} Claps
        </Button>
        <Button
          variant={isBookmarked ? "contained" : "outlined"}
          startIcon={<BookmarkBorder />}
          onClick={handleBookmark}
          size="large"
        >
          {isBookmarked ? 'Bookmarked' : 'Bookmark'}
        </Button>
        <Button
          variant="outlined"
          startIcon={<Share />}
          onClick={handleShare}
          size="large"
        >
          Share
        </Button>
      </Box>
    </Container>
  );
};

export default BlogDetail;
