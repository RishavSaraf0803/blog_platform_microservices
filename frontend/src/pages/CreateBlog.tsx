import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Container,
  Box,
  TextField,
  Button,
  Typography,
  Chip,
  Stack,
  Select,
  MenuItem,
  FormControl,
  InputLabel,
  Switch,
  FormControlLabel,
  Alert,
  Paper,
  CircularProgress
} from '@mui/material';
import ReactQuill from 'react-quill';
import 'react-quill/dist/quill.snow.css';
import apiService from '../services/api';
import { useAuth } from '../contexts/AuthContext';

const CATEGORIES = [
  'Technology',
  'Programming',
  'Web Development',
  'Mobile Development',
  'Data Science',
  'AI & Machine Learning',
  'DevOps',
  'Cloud Computing',
  'Cybersecurity',
  'Design',
  'Business',
  'Productivity',
  'Tutorial',
  'Opinion',
  'News',
  'Other'
];

const CreateBlog: React.FC = () => {
  const navigate = useNavigate();
  const { user } = useAuth();

  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [excerpt, setExcerpt] = useState('');
  const [category, setCategory] = useState('');
  const [tagInput, setTagInput] = useState('');
  const [tags, setTags] = useState<string[]>([]);
  const [coverImageUrl, setCoverImageUrl] = useState('');
  const [isPremium, setIsPremium] = useState(false);
  const [publishImmediately, setPublishImmediately] = useState(false);

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const modules = {
    toolbar: [
      [{ 'header': [1, 2, 3, false] }],
      ['bold', 'italic', 'underline', 'strike'],
      ['blockquote', 'code-block'],
      [{ 'list': 'ordered'}, { 'list': 'bullet' }],
      [{ 'indent': '-1'}, { 'indent': '+1' }],
      ['link', 'image'],
      ['clean']
    ],
  };

  const handleAddTag = () => {
    if (tagInput.trim() && !tags.includes(tagInput.trim())) {
      setTags([...tags, tagInput.trim()]);
      setTagInput('');
    }
  };

  const handleRemoveTag = (tagToRemove: string) => {
    setTags(tags.filter(tag => tag !== tagToRemove));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!user) {
      setError('You must be logged in to create a blog post');
      return;
    }

    if (!title.trim()) {
      setError('Title is required');
      return;
    }

    if (!content.trim() || content.length < 50) {
      setError('Content must be at least 50 characters');
      return;
    }

    setLoading(true);
    setError('');

    try {
      const postData = {
        authorId: user.id,
        title: title.trim(),
        content: content.trim(),
        excerpt: excerpt.trim() || undefined,
        coverImageUrl: coverImageUrl.trim() || undefined,
        tags: tags.length > 0 ? tags : undefined,
        category: category || undefined,
        isPremium,
        publishImmediately
      };

      const createdPost = await apiService.createBlogPost(postData);

      // Navigate to the created post
      navigate(`/blog/${createdPost.postId}`);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to create blog post');
    } finally {
      setLoading(false);
    }
  };

  const handleSaveDraft = async () => {
    if (!user) {
      setError('You must be logged in to save a draft');
      return;
    }

    setLoading(true);
    setError('');

    try {
      const postData = {
        authorId: user.id,
        title: title.trim() || 'Untitled Draft',
        content: content.trim() || ' ',
        excerpt: excerpt.trim() || undefined,
        coverImageUrl: coverImageUrl.trim() || undefined,
        tags: tags.length > 0 ? tags : undefined,
        category: category || undefined,
        isPremium,
        publishImmediately: false
      };

      await apiService.createBlogPost(postData);
      navigate('/profile');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to save draft');
    } finally {
      setLoading(false);
    }
  };

  if (!user) {
    return (
      <Container>
        <Box sx={{ mt: 4, textAlign: 'center' }}>
          <Typography variant="h5">
            Please log in to create a blog post
          </Typography>
          <Button
            variant="contained"
            onClick={() => navigate('/login')}
            sx={{ mt: 2 }}
          >
            Log In
          </Button>
        </Box>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg">
      <Box sx={{ mt: 4, mb: 4 }}>
        <Typography variant="h4" gutterBottom>
          Create New Blog Post
        </Typography>

        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        <Paper elevation={2} sx={{ p: 3 }}>
          <form onSubmit={handleSubmit}>
            <Stack spacing={3}>
              {/* Title */}
              <TextField
                label="Title"
                fullWidth
                required
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="Enter an engaging title..."
                inputProps={{ maxLength: 200 }}
                helperText={`${title.length}/200 characters`}
              />

              {/* Excerpt */}
              <TextField
                label="Excerpt"
                fullWidth
                multiline
                rows={2}
                value={excerpt}
                onChange={(e) => setExcerpt(e.target.value)}
                placeholder="Brief summary (optional - auto-generated if left empty)"
                inputProps={{ maxLength: 300 }}
                helperText={`${excerpt.length}/300 characters`}
              />

              {/* Category */}
              <FormControl fullWidth>
                <InputLabel>Category</InputLabel>
                <Select
                  value={category}
                  label="Category"
                  onChange={(e) => setCategory(e.target.value)}
                >
                  <MenuItem value="">
                    <em>None</em>
                  </MenuItem>
                  {CATEGORIES.map((cat) => (
                    <MenuItem key={cat} value={cat}>
                      {cat}
                    </MenuItem>
                  ))}
                </Select>
              </FormControl>

              {/* Tags */}
              <Box>
                <TextField
                  label="Add Tags"
                  fullWidth
                  value={tagInput}
                  onChange={(e) => setTagInput(e.target.value)}
                  onKeyPress={(e) => {
                    if (e.key === 'Enter') {
                      e.preventDefault();
                      handleAddTag();
                    }
                  }}
                  placeholder="Press Enter to add tag"
                  InputProps={{
                    endAdornment: (
                      <Button onClick={handleAddTag} size="small">
                        Add
                      </Button>
                    ),
                  }}
                />
                <Box sx={{ mt: 1 }}>
                  {tags.map((tag) => (
                    <Chip
                      key={tag}
                      label={tag}
                      onDelete={() => handleRemoveTag(tag)}
                      sx={{ mr: 1, mb: 1 }}
                    />
                  ))}
                </Box>
              </Box>

              {/* Cover Image URL */}
              <TextField
                label="Cover Image URL"
                fullWidth
                value={coverImageUrl}
                onChange={(e) => setCoverImageUrl(e.target.value)}
                placeholder="https://example.com/image.jpg"
              />

              {/* Content Editor */}
              <Box>
                <Typography variant="subtitle1" gutterBottom>
                  Content *
                </Typography>
                <ReactQuill
                  theme="snow"
                  value={content}
                  onChange={setContent}
                  modules={modules}
                  style={{ height: '400px', marginBottom: '50px' }}
                />
              </Box>

              {/* Options */}
              <Stack direction="row" spacing={2}>
                <FormControlLabel
                  control={
                    <Switch
                      checked={isPremium}
                      onChange={(e) => setIsPremium(e.target.checked)}
                    />
                  }
                  label="Premium Content"
                />
                <FormControlLabel
                  control={
                    <Switch
                      checked={publishImmediately}
                      onChange={(e) => setPublishImmediately(e.target.checked)}
                    />
                  }
                  label="Publish Immediately"
                />
              </Stack>

              {/* Action Buttons */}
              <Stack direction="row" spacing={2} justifyContent="flex-end">
                <Button
                  variant="outlined"
                  onClick={() => navigate(-1)}
                  disabled={loading}
                >
                  Cancel
                </Button>
                <Button
                  variant="outlined"
                  onClick={handleSaveDraft}
                  disabled={loading}
                >
                  Save as Draft
                </Button>
                <Button
                  type="submit"
                  variant="contained"
                  disabled={loading}
                >
                  {loading ? (
                    <CircularProgress size={24} />
                  ) : publishImmediately ? (
                    'Publish'
                  ) : (
                    'Create Post'
                  )}
                </Button>
              </Stack>
            </Stack>
          </form>
        </Paper>
      </Box>
    </Container>
  );
};

export default CreateBlog;
