import React, { useState, useEffect } from 'react';
import {
  Container,
  Paper,
  Typography,
  Box,
  Avatar,
  Button,
  Grid,
  Card,
  CardContent,
  Chip,
  CircularProgress,
  Alert,
} from '@mui/material';
import { Edit, PersonAdd, PersonRemove } from '@mui/icons-material';
import { useAuth } from '../contexts/AuthContext';
import { User, BlogPost } from '../types';
import apiService from '../services/api';

const Profile: React.FC = () => {
  const { user } = useAuth();
  const [profile, setProfile] = useState<User | null>(null);
  const [userBlogs, setUserBlogs] = useState<BlogPost[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (user) {
      fetchProfile();
    }
  }, [user]);

  const fetchProfile = async () => {
    try {
      setLoading(true);
      const profileData = await apiService.getUserProfile(user!.id);
      setProfile(profileData);
      
      // Fetch user's blogs
      const blogs = await apiService.getBlogsByCategory(''); // Get all blogs for now
      setUserBlogs(blogs.filter(blog => blog.authorId === user!.id));
    } catch (err) {
      setError('Failed to fetch profile');
      console.error('Error fetching profile:', err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <Container maxWidth="lg" sx={{ mt: 4, textAlign: 'center' }}>
        <CircularProgress />
      </Container>
    );
  }

  if (error || !profile) {
    return (
      <Container maxWidth="lg" sx={{ mt: 4 }}>
        <Alert severity="error">{error || 'Profile not found'}</Alert>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg" sx={{ mt: 4 }}>
      {/* Profile Header */}
      <Paper elevation={3} sx={{ p: 4, mb: 4 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
          <Avatar
            sx={{
              width: 120,
              height: 120,
              fontSize: '3rem',
              mr: 3,
            }}
          >
            {profile.username.charAt(0).toUpperCase()}
          </Avatar>
          <Box sx={{ flexGrow: 1 }}>
            <Typography variant="h3" component="h1" gutterBottom>
              {profile.username}
            </Typography>
            <Typography variant="h6" color="text.secondary" paragraph>
              {profile.bio || 'No bio available'}
            </Typography>
            <Box sx={{ display: 'flex', gap: 2, mb: 2 }}>
              <Typography variant="body1">
                <strong>{profile.followersCount}</strong> Followers
              </Typography>
              <Typography variant="body1">
                <strong>{userBlogs.length}</strong> Posts
              </Typography>
            </Box>
            {profile.isPremium && (
              <Chip label="Premium Member" color="primary" />
            )}
          </Box>
          <Button
            variant="outlined"
            startIcon={<Edit />}
            sx={{ alignSelf: 'flex-start' }}
          >
            Edit Profile
          </Button>
        </Box>
      </Paper>

      {/* User's Blogs */}
      <Typography variant="h4" component="h2" gutterBottom>
        My Posts
      </Typography>
      
      {userBlogs.length === 0 ? (
        <Paper elevation={1} sx={{ p: 4, textAlign: 'center' }}>
          <Typography variant="h6" color="text.secondary">
            No posts yet
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
            Start writing your first post!
          </Typography>
        </Paper>
      ) : (
        <Grid container spacing={3}>
          {userBlogs.map((blog) => (
            <Grid item xs={12} md={6} lg={4} key={blog.postId}>
              <Card sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
                {blog.featuredImageUrl && (
                  <img
                    src={blog.featuredImageUrl}
                    alt={blog.title}
                    style={{
                      width: '100%',
                      height: '200px',
                      objectFit: 'cover',
                    }}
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
                    {new Date(blog.createdAt).toLocaleDateString()} • {blog.views} views • {blog.claps} claps
                  </Typography>
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      )}
    </Container>
  );
};

export default Profile;
