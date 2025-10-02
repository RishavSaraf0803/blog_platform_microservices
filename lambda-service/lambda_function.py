import json
import boto3
import requests
import os
from datetime import datetime
from typing import Dict, List, Any
import logging
from bs4 import BeautifulSoup
import markdown
from PIL import Image
import io
import base64

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# Initialize AWS clients
s3_client = boto3.client('s3')

class BlogProcessor:
    def __init__(self):
        self.api_base_url = os.getenv('API_BASE_URL', 'http://localhost:8080')
        self.bucket_name = os.getenv('S3_BUCKET_NAME', 'blog-content-bucket')
        self.processed_files = set()
        
    def extract_text_from_html(self, html_content: str) -> str:
        """Extract clean text from HTML content"""
        soup = BeautifulSoup(html_content, 'html.parser')
        return soup.get_text()
    
    def extract_excerpt(self, content: str, max_length: int = 200) -> str:
        """Extract excerpt from content"""
        if len(content) <= max_length:
            return content
        return content[:max_length].rsplit(' ', 1)[0] + '...'
    
    def extract_tags_from_content(self, content: str, title: str) -> List[str]:
        """Extract relevant tags from content and title"""
        # Simple keyword extraction - in production, use NLP libraries
        keywords = ['technology', 'programming', 'web development', 'data science', 
                   'machine learning', 'artificial intelligence', 'cloud computing',
                   'devops', 'frontend', 'backend', 'database', 'security',
                   'mobile development', 'react', 'python', 'java', 'javascript']
        
        text = (content + ' ' + title).lower()
        found_tags = [tag for tag in keywords if tag in text]
        
        # Add some generic tags if none found
        if not found_tags:
            found_tags = ['general', 'blog']
            
        return found_tags[:5]  # Limit to 5 tags
    
    def process_markdown_file(self, content: str) -> Dict[str, Any]:
        """Process markdown content and convert to HTML"""
        # Convert markdown to HTML
        html_content = markdown.markdown(content)
        
        # Extract metadata if present
        lines = content.split('\n')
        metadata = {}
        
        if lines[0].startswith('---'):
            # YAML front matter
            end_index = lines[1:].index('---') + 1 if '---' in lines[1:] else len(lines)
            for line in lines[1:end_index]:
                if ':' in line:
                    key, value = line.split(':', 1)
                    metadata[key.strip()] = value.strip().strip('"\'')
        
        return {
            'html_content': html_content,
            'metadata': metadata
        }
    
    def download_and_process_image(self, image_url: str) -> str:
        """Download and process image from S3"""
        try:
            # For now, return the original URL
            # In production, you might want to resize, compress, or convert images
            return image_url
        except Exception as e:
            logger.error(f"Error processing image {image_url}: {str(e)}")
            return None
    
    def create_blog_post(self, file_key: str, content: str, metadata: Dict[str, Any]) -> Dict[str, Any]:
        """Create a blog post object from processed content"""
        processed_content = self.process_markdown_file(content)
        
        # Extract title from metadata or filename
        title = metadata.get('title', file_key.split('/')[-1].replace('.md', '').replace('-', ' ').title())
        
        # Extract author from metadata or use default
        author = metadata.get('author', 'Anonymous')
        
        # Extract category from metadata or infer from content
        category = metadata.get('category', 'General')
        
        # Extract tags
        tags = metadata.get('tags', '').split(',') if metadata.get('tags') else []
        if not tags:
            tags = self.extract_tags_from_content(processed_content['html_content'], title)
        
        # Clean tags
        tags = [tag.strip().lower() for tag in tags if tag.strip()]
        
        # Extract excerpt
        text_content = self.extract_text_from_html(processed_content['html_content'])
        excerpt = self.extract_excerpt(text_content)
        
        # Extract featured image
        featured_image = metadata.get('featured_image')
        if featured_image:
            featured_image = self.download_and_process_image(featured_image)
        
        blog_post = {
            'postId': f"s3_{file_key.replace('/', '_').replace('.md', '')}",
            'authorId': 's3_processor',  # Default author for S3 processed content
            'title': title,
            'content': processed_content['html_content'],
            'excerpt': excerpt,
            'tags': tags,
            'status': 'PUBLISHED',
            'publishedAt': datetime.utcnow().isoformat(),
            'createdAt': datetime.utcnow().isoformat(),
            'updatedAt': datetime.utcnow().isoformat(),
            'claps': 0,
            'views': 0,
            'bookmarkedBy': [],
            'category': category,
            'featuredImageUrl': featured_image,
            'source': 's3',
            'sourceKey': file_key
        }
        
        return blog_post
    
    def send_to_blog_service(self, blog_post: Dict[str, Any]) -> bool:
        """Send processed blog post to the blog service"""
        try:
            url = f"{self.api_base_url}/api/v1/blog/posts/s3-processed"
            headers = {
                'Content-Type': 'application/json',
                'Authorization': f"Bearer {os.getenv('API_TOKEN', '')}"
            }
            
            response = requests.post(url, json=blog_post, headers=headers)
            
            if response.status_code in [200, 201]:
                logger.info(f"Successfully sent blog post: {blog_post['title']}")
                return True
            else:
                logger.error(f"Failed to send blog post. Status: {response.status_code}, Response: {response.text}")
                return False
                
        except Exception as e:
            logger.error(f"Error sending blog post to service: {str(e)}")
            return False
    
    def process_s3_file(self, bucket: str, key: str) -> bool:
        """Process a single S3 file"""
        try:
            logger.info(f"Processing file: {key}")
            
            # Download file from S3
            response = s3_client.get_object(Bucket=bucket, Key=key)
            content = response['Body'].read().decode('utf-8')
            
            # Process the content
            metadata = {}
            blog_post = self.create_blog_post(key, content, metadata)
            
            # Send to blog service
            success = self.send_to_blog_service(blog_post)
            
            if success:
                self.processed_files.add(key)
                logger.info(f"Successfully processed: {key}")
            
            return success
            
        except Exception as e:
            logger.error(f"Error processing file {key}: {str(e)}")
            return False
    
    def list_s3_files(self, bucket: str, prefix: str = '') -> List[str]:
        """List all files in S3 bucket with given prefix"""
        try:
            response = s3_client.list_objects_v2(
                Bucket=bucket,
                Prefix=prefix
            )
            
            files = []
            if 'Contents' in response:
                for obj in response['Contents']:
                    if obj['Key'].endswith('.md'):  # Only process markdown files
                        files.append(obj['Key'])
            
            return files
            
        except Exception as e:
            logger.error(f"Error listing S3 files: {str(e)}")
            return []
    
    def process_all_files(self) -> Dict[str, Any]:
        """Process all files in the S3 bucket"""
        logger.info("Starting S3 blog processing")
        
        files = self.list_s3_files(self.bucket_name, 'blogs/')
        total_files = len(files)
        processed_count = 0
        failed_count = 0
        
        for file_key in files:
            if file_key not in self.processed_files:
                if self.process_s3_file(self.bucket_name, file_key):
                    processed_count += 1
                else:
                    failed_count += 1
        
        result = {
            'status': 'completed',
            'total_files': total_files,
            'processed_count': processed_count,
            'failed_count': failed_count,
            'timestamp': datetime.utcnow().isoformat()
        }
        
        logger.info(f"Processing completed: {result}")
        return result

def lambda_handler(event, context):
    """AWS Lambda handler function"""
    try:
        processor = BlogProcessor()
        
        # Check if this is a manual trigger or S3 event
        if 'Records' in event:
            # S3 event trigger
            processed_count = 0
            for record in event['Records']:
                if record['eventName'].startswith('ObjectCreated'):
                    bucket = record['s3']['bucket']['name']
                    key = record['s3']['object']['key']
                    
                    if key.endswith('.md'):
                        if processor.process_s3_file(bucket, key):
                            processed_count += 1
            
            return {
                'statusCode': 200,
                'body': json.dumps({
                    'message': f'Processed {processed_count} files',
                    'status': 'success'
                })
            }
        else:
            # Manual trigger - process all files
            result = processor.process_all_files()
            
            return {
                'statusCode': 200,
                'body': json.dumps(result)
            }
            
    except Exception as e:
        logger.error(f"Lambda execution failed: {str(e)}")
        return {
            'statusCode': 500,
            'body': json.dumps({
                'error': str(e),
                'status': 'failed'
            })
        }

# For local testing
if __name__ == "__main__":
    # Test the processor locally
    processor = BlogProcessor()
    result = processor.process_all_files()
    print(json.dumps(result, indent=2))
