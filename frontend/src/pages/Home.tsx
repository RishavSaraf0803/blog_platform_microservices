import React, { useState, useEffect } from 'react';
import {
  Container,
  Typography,
  Grid,
  Card,
  CardContent,
  CardMedia,
  CardActions,
  Button,
  Box,
  Chip,
  CircularProgress,
  Alert,
} from '@mui/material';
import { TrendingUp, Visibility, ThumbUp, BookmarkBorder } from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { BlogPost } from '../types';
import apiService from '../services/api';

const Home: React.FC = () => {
  const navigate = useNavigate();
  const [trendingBlogs, setTrendingBlogs] = useState<BlogPost[]>([]);
  const [recentBlogs, setRecentBlogs] = useState<BlogPost[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        const [trending, recent] = await Promise.all([
          apiService.getTrendingBlogs(),
          apiService.getBlogs(0, 6)
        ]);
        setTrendingBlogs(trending);
        setRecentBlogs(recent);
      } catch (err) {
        setError('Failed to fetch blogs');
        console.error('Error fetching blogs:', err);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  const handleBlogClick = (blogId: string) => {
    navigate(`/blogs/${blogId}`);
  };

  const handleS3Processing = async () => {
    try {
      await apiService.triggerS3Processing();
      alert('S3 processing triggered successfully!');
    } catch (err) {
      alert('Failed to trigger S3 processing');
      console.error('Error triggering S3 processing:', err);
    }
  };

  if (loading) {
    return (
      <Container maxWidth="lg" sx={{ mt: 4, textAlign: 'center' }}>
        <CircularProgress />
      </Container>
    );
  }

  if (error) {
    return (
      <Container maxWidth="lg" sx={{ mt: 4 }}>
        <Alert severity="error">{error}</Alert>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg" sx={{ mt: 4 }}>
      <Box sx={{ mb: 4 }}>
        <Typography variant="h3" component="h1" gutterBottom>
          Welcome to BlogPlatform
        </Typography>
        <Typography variant="h6" color="text.secondary" paragraph>
          Discover amazing stories, share your thoughts, and connect with writers from around the world.
        </Typography>
        <Button
          variant="contained"
          color="primary"
          onClick={handleS3Processing}
          sx={{ mt: 2 }}
        >
          Process S3 Blogs
        </Button>
      </Box>

      {/* Trending Blogs Section */}
      <Box sx={{ mb: 6 }}>
        <Typography variant="h4" component="h2" gutterBottom sx={{ display: 'flex', alignItems: 'center' }}>
          <TrendingUp sx={{ mr: 1 }} />
          Trending Stories
        </Typography>
        <Grid container spacing={3}>
          {trendingBlogs.map((blog) => (
            <Grid item xs={12} md={6} lg={4} key={blog.postId}>
              <Card sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
                {blog.featuredImageUrl && (
                  <CardMedia
                    component="img"
                    height="200"
                    image={blog.featuredImageUrl}
                    alt={blog.title}
                  />
                )}
                <CardContent sx={{ flexGrow: 1 }}>
                  <Typography variant="h6" component="h3" gutterBottom>
                    {blog.title}
                  </Typography>
                  <Typography variant="body2" color="text.secondary" paragraph>
                    {blog.excerpt}
                  </Typography>
                  <Box sx={{ display: 'flex', gap: 1, mb: 2 }}>
                    {blog.tags.slice(0, 3).map((tag) => (
                      <Chip key={tag} label={tag} size="small" />
                    ))}
                  </Box>
                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
                    <Box sx={{ display: 'flex', alignItems: 'center' }}>
                      <Visibility sx={{ mr: 0.5, fontSize: 16 }} />
                      <Typography variant="body2">{blog.views}</Typography>
                    </Box>
                    <Box sx={{ display: 'flex', alignItems: 'center' }}>
                      <ThumbUp sx={{ mr: 0.5, fontSize: 16 }} />
                      <Typography variant="body2">{blog.claps}</Typography>
                    </Box>
                  </Box>
                </CardContent>
                <CardActions>
                  <Button size="small" onClick={() => handleBlogClick(blog.postId)}>
                    Read More
                  </Button>
                  <Button size="small" startIcon={<BookmarkBorder />}>
                    Bookmark
                  </Button>
                </CardActions>
              </Card>
            </Grid>
          ))}
        </Grid>
      </Box>

      {/* Recent Blogs Section */}
      <Box>
        <Typography variant="h4" component="h2" gutterBottom>
          Latest Stories
        </Typography>
        <Grid container spacing={3}>
          {recentBlogs.map((blog) => (
            <Grid item xs={12} md={6} lg={4} key={blog.postId}>
              <Card sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
                {blog.featuredImageUrl && (
                  <CardMedia
                    component="img"
                    height="200"
                    image={blog.featuredImageUrl}
                    alt={blog.title}
                  />
                )}
                <CardContent sx={{ flexGrow: 1 }}>
                  <Typography variant="h6" component="h3" gutterBottom>
                    {blog.title}
                  </Typography>
                  <Typography variant="body2" color="text.secondary" paragraph>
                    {blog.excerpt}
                  </Typography>
                  <Box sx={{ display: 'flex', gap: 1, mb: 2 }}>
                    {blog.tags.slice(0, 3).map((tag) => (
                      <Chip key={tag} label={tag} size="small" />
                    ))}
                  </Box>
                  <Typography variant="caption" color="text.secondary">
                    By {blog.author?.username} • {new Date(blog.createdAt).toLocaleDateString()}
                  </Typography>
                </CardContent>
                <CardActions>
                  <Button size="small" onClick={() => handleBlogClick(blog.postId)}>
                    Read More
                  </Button>
                </CardActions>
              </Card>
            </Grid>
          ))}
        </Grid>
      </Box>
    </Container>
  );
};

export default Home;
