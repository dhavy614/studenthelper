# 🚀 AWS Deployment Guide - Student Helper Platform

## Overview
Deploy your full-stack application on AWS with production-grade infrastructure:
- **Backend**: AWS Elastic Beanstalk (Node.js)
- **Frontend**: AWS S3 + CloudFront (CDN)
- **Database**: MongoDB Atlas (already configured)
- **Images**: Cloudinary (already configured)

---

## 🎯 AWS Architecture

```
User Request
    ↓
CloudFront (CDN) → S3 (Frontend Static Files)
    ↓
Application Load Balancer
    ↓
Elastic Beanstalk (Backend API)
    ↓
MongoDB Atlas (Database) + Cloudinary (Images)
```

---

## 💰 Estimated AWS Costs

| Service | Free Tier | After Free Tier |
|---------|-----------|-----------------|
| Elastic Beanstalk | ✅ Free (pay for EC2) | - |
| EC2 t2.micro | ✅ 750 hrs/month (1st year) | ~$8/month |
| S3 | ✅ 5GB storage | $0.023/GB |
| CloudFront | ✅ 50GB/month | $0.085/GB |
| Route 53 | ❌ $0.50/hosted zone | $0.50/month |

**First Year**: ~$0-5/month (with free tier)  
**After First Year**: ~$15-25/month

---

## 📋 Prerequisites

1. **AWS Account** - [Sign up here](https://aws.amazon.com/)
2. **AWS CLI** - Install command line tools
3. **EB CLI** - Elastic Beanstalk CLI
4. **Git** - Version control
5. **Domain (Optional)** - For custom domain

---

## 🔧 Part 1: Backend Deployment (Elastic Beanstalk)

### Step 1.1: Install AWS CLI & EB CLI

**Windows (PowerShell as Administrator):**
```powershell
# Install AWS CLI
msiexec.exe /i https://awscli.amazonaws.com/AWSCLIV2.msi

# Verify installation
aws --version

# Install EB CLI
pip install awsebcli

# Verify EB CLI
eb --version
```

### Step 1.2: Configure AWS Credentials

```bash
# Configure AWS credentials
aws configure

# Enter your credentials:
# AWS Access Key ID: [Your Access Key]
# AWS Secret Access Key: [Your Secret Key]
# Default region name: ap-south-1  # or your preferred region
# Default output format: json
```

**Get AWS Credentials:**
1. Go to [AWS Console](https://console.aws.amazon.com/)
2. Click your name → **Security Credentials**
3. Create **Access Key** → Download credentials

### Step 1.3: Prepare Backend for AWS

Navigate to backend directory:
```bash
cd backend
```

Create `.ebignore` file:
```
# .ebignore
node_modules/
.env
*.log
.git/
test-*.js
check-database.js
```

Create `.npmrc` file (optional, for faster deployments):
```
# .npmrc
production=true
```

### Step 1.4: Initialize Elastic Beanstalk

```bash
# Initialize EB application
eb init

# Follow prompts:
# 1. Select region: ap-south-1 (or your region)
# 2. Create new application: student-helper-backend
# 3. Platform: Node.js
# 4. Platform branch: Node.js 18 running on 64bit Amazon Linux 2
# 5. CodeCommit: No
# 6. SSH: Yes (recommended for debugging)
```

This creates `.elasticbeanstalk/config.yml`

### Step 1.5: Create Environment & Deploy

```bash
# Create environment and deploy
eb create student-helper-prod

# Follow prompts:
# 1. Environment name: student-helper-prod
# 2. DNS CNAME prefix: student-helper-api (must be unique globally)
# 3. Load balancer type: application

# Wait 10-15 minutes for deployment...
```

### Step 1.6: Set Environment Variables

```bash
# Set all environment variables
eb setenv \
  MONGODB_URI="your_mongodb_atlas_connection_string" \
  JWT_SECRET="your_jwt_secret_key_min_64_characters" \
  CLOUDINARY_CLOUD_NAME="your_cloudinary_cloud_name" \
  CLOUDINARY_API_KEY="your_cloudinary_api_key" \
  CLOUDINARY_API_SECRET="your_cloudinary_api_secret" \
  NODE_ENV="production" \
  PORT="8080" \
  FRONTEND_URL="https://your-domain.com"

# This will trigger a deployment
```

**Important**: AWS Elastic Beanstalk uses port 8080 by default for Node.js apps.

### Step 1.7: Configure Nginx (Reverse Proxy)

Create `.platform/nginx/conf.d/proxy.conf`:
```bash
mkdir -p .platform/nginx/conf.d
```

Create file: `.platform/nginx/conf.d/proxy.conf`
```nginx
client_max_body_size 50M;

location / {
    proxy_pass http://127.0.0.1:8080;
    proxy_http_version 1.1;
    proxy_set_header Upgrade $http_upgrade;
    proxy_set_header Connection 'upgrade';
    proxy_set_header Host $host;
    proxy_cache_bypass $http_upgrade;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
}
```

### Step 1.8: Deploy Configuration

```bash
# Deploy updated configuration
eb deploy
```

### Step 1.9: Get Backend URL

```bash
# Get your backend URL
eb status

# Output will show:
# CNAME: student-helper-api.ap-south-1.elasticbeanstalk.com
```

Your backend URL: `http://student-helper-api.ap-south-1.elasticbeanstalk.com`

### Step 1.10: Enable HTTPS (Recommended)

1. Go to [AWS Certificate Manager](https://console.aws.amazon.com/acm/)
2. **Request Certificate** → Public certificate
3. Add domain names: `api.yourdomain.com`
4. Validation method: **DNS validation**
5. Add CNAME records to your domain DNS

Then configure load balancer:
```bash
# Go to EB Console → Configuration → Load Balancer
# Add listener: HTTPS (port 443)
# Select your SSL certificate
# Save and apply
```

---

## 🎨 Part 2: Frontend Deployment (S3 + CloudFront)

### Step 2.1: Build Frontend for Production

```bash
cd frontend
```

Create `.env.production`:
```env
VITE_API_BASE_URL=http://student-helper-api.ap-south-1.elasticbeanstalk.com/api
```

Build the application:
```bash
npm install
npm run build
```

This creates `dist/` folder with optimized static files.

### Step 2.2: Create S3 Bucket

**Option A: AWS Console**
1. Go to [S3 Console](https://s3.console.aws.amazon.com/)
2. Click **Create bucket**
3. Bucket name: `student-helper-frontend` (must be globally unique)
4. Region: Same as your backend (e.g., ap-south-1)
5. Uncheck **Block all public access** ⚠️
6. Acknowledge public access warning
7. Click **Create bucket**

**Option B: AWS CLI**
```bash
# Create S3 bucket
aws s3 mb s3://student-helper-frontend --region ap-south-1

# Enable static website hosting
aws s3 website s3://student-helper-frontend \
  --index-document index.html \
  --error-document index.html
```

### Step 2.3: Configure Bucket Policy

Create file: `s3-bucket-policy.json`
```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Sid": "PublicReadGetObject",
      "Effect": "Allow",
      "Principal": "*",
      "Action": "s3:GetObject",
      "Resource": "arn:aws:s3:::student-helper-frontend/*"
    }
  ]
}
```

Apply policy:
```bash
aws s3api put-bucket-policy \
  --bucket student-helper-frontend \
  --policy file://s3-bucket-policy.json
```

### Step 2.4: Upload Frontend Files

```bash
# Upload all files from dist/ folder
aws s3 sync dist/ s3://student-helper-frontend --delete

# Enable gzip compression for performance
aws s3 sync dist/ s3://student-helper-frontend \
  --delete \
  --cache-control "public, max-age=31536000" \
  --exclude "index.html" \
  --exclude "*.html"

# HTML files with shorter cache
aws s3 sync dist/ s3://student-helper-frontend \
  --exclude "*" \
  --include "*.html" \
  --cache-control "public, max-age=0, must-revalidate"
```

Your S3 website URL: `http://student-helper-frontend.s3-website.ap-south-1.amazonaws.com`

### Step 2.5: Create CloudFront Distribution

**Using AWS Console:**

1. Go to [CloudFront Console](https://console.aws.amazon.com/cloudfront/)
2. Click **Create Distribution**
3. Configure:

   **Origin Settings:**
   - Origin domain: `student-helper-frontend.s3.ap-south-1.amazonaws.com`
   - Origin path: Leave empty
   - Name: `S3-student-helper-frontend`
   - Origin access: **Public**

   **Default Cache Behavior:**
   - Viewer protocol policy: **Redirect HTTP to HTTPS**
   - Allowed HTTP methods: **GET, HEAD, OPTIONS**
   - Cache policy: **CachingOptimized**

   **Settings:**
   - Price class: **Use all edge locations** (or choose based on budget)
   - Alternate domain names (CNAME): `yourdomain.com`, `www.yourdomain.com`
   - Custom SSL certificate: Select your certificate (must create in us-east-1)
   - Default root object: `index.html`

4. Click **Create Distribution**
5. Wait 10-20 minutes for deployment

**Using AWS CLI:**
```bash
# Create distribution (basic config)
aws cloudfront create-distribution \
  --origin-domain-name student-helper-frontend.s3.ap-south-1.amazonaws.com \
  --default-root-object index.html
```

### Step 2.6: Configure Error Pages (for React Router)

1. Go to CloudFront → Your distribution
2. Click **Error Pages** tab
3. **Create Custom Error Response**:
   - HTTP Error Code: **403 Forbidden**
   - Customize Error Response: **Yes**
   - Response Page Path: `/index.html`
   - HTTP Response Code: **200 OK**
4. Repeat for **404 Not Found**

### Step 2.7: Get CloudFront URL

Your CloudFront URL: `https://d1234abcd5678.cloudfront.net`

---

## 🌐 Part 3: Custom Domain Setup (Optional)

### Step 3.1: Register Domain
- Use Route 53, GoDaddy, Namecheap, etc.
- Example: `studenthelper.com`

### Step 3.2: Create SSL Certificate

1. Go to [AWS Certificate Manager (ACM)](https://console.aws.amazon.com/acm/)
2. **Important**: Switch region to **US East (N. Virginia) us-east-1** for CloudFront
3. Click **Request Certificate**
4. Certificate type: **Public certificate**
5. Domain names:
   - `studenthelper.com`
   - `www.studenthelper.com`
   - `api.studenthelper.com`
6. Validation: **DNS validation**
7. Click **Request**
8. Add CNAME records to your domain DNS (auto-provided)
9. Wait for validation (5-30 minutes)

### Step 3.3: Configure Route 53 DNS

**For Frontend (CloudFront):**
1. Go to Route 53 → Hosted Zones
2. Create **A Record** (Alias):
   - Name: `studenthelper.com`
   - Type: **A - IPv4 address**
   - Alias: **Yes**
   - Alias Target: Your CloudFront distribution
3. Create **A Record** for www:
   - Name: `www.studenthelper.com`
   - Alias to same CloudFront

**For Backend (Elastic Beanstalk):**
1. Create **CNAME Record**:
   - Name: `api.studenthelper.com`
   - Type: **CNAME**
   - Value: `student-helper-api.ap-south-1.elasticbeanstalk.com`

### Step 3.4: Update Environment Variables

Update backend FRONTEND_URL:
```bash
cd backend
eb setenv FRONTEND_URL="https://studenthelper.com"
```

Update frontend build:
```bash
cd frontend
# Update .env.production
VITE_API_BASE_URL=https://api.studenthelper.com/api

# Rebuild and redeploy
npm run build
aws s3 sync dist/ s3://student-helper-frontend --delete
aws cloudfront create-invalidation --distribution-id YOUR_DIST_ID --paths "/*"
```

---

## 🔄 Continuous Deployment with GitHub Actions

### Create `.github/workflows/deploy-backend.yml`

```yaml
name: Deploy Backend to AWS EB

on:
  push:
    branches: [main]
    paths:
      - 'backend/**'

jobs:
  deploy:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Setup Node.js
      uses: actions/setup-node@v3
      with:
        node-version: '18'
    
    - name: Install dependencies
      run: cd backend && npm ci
    
    - name: Configure AWS credentials
      uses: aws-actions/configure-aws-credentials@v2
      with:
        aws-access-key-id: ${{ secrets.AWS_ACCESS_KEY_ID }}
        aws-secret-access-key: ${{ secrets.AWS_SECRET_ACCESS_KEY }}
        aws-region: ap-south-1
    
    - name: Install EB CLI
      run: pip install awsebcli
    
    - name: Deploy to Elastic Beanstalk
      run: |
        cd backend
        eb deploy student-helper-prod
```

### Create `.github/workflows/deploy-frontend.yml`

```yaml
name: Deploy Frontend to S3 + CloudFront

on:
  push:
    branches: [main]
    paths:
      - 'frontend/**'

jobs:
  deploy:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Setup Node.js
      uses: actions/setup-node@v3
      with:
        node-version: '18'
    
    - name: Install and Build
      run: |
        cd frontend
        npm ci
        npm run build
      env:
        VITE_API_BASE_URL: ${{ secrets.VITE_API_BASE_URL }}
    
    - name: Configure AWS credentials
      uses: aws-actions/configure-aws-credentials@v2
      with:
        aws-access-key-id: ${{ secrets.AWS_ACCESS_KEY_ID }}
        aws-secret-access-key: ${{ secrets.AWS_SECRET_ACCESS_KEY }}
        aws-region: ap-south-1
    
    - name: Deploy to S3
      run: |
        cd frontend
        aws s3 sync dist/ s3://student-helper-frontend --delete
    
    - name: Invalidate CloudFront
      run: |
        aws cloudfront create-invalidation \
          --distribution-id ${{ secrets.CLOUDFRONT_DISTRIBUTION_ID }} \
          --paths "/*"
```

**Add GitHub Secrets:**
1. Go to your GitHub repo → Settings → Secrets
2. Add:
   - `AWS_ACCESS_KEY_ID`
   - `AWS_SECRET_ACCESS_KEY`
   - `VITE_API_BASE_URL`
   - `CLOUDFRONT_DISTRIBUTION_ID`

---

## 🐛 Troubleshooting

### Backend Issues

**Check logs:**
```bash
eb logs
# or
eb ssh  # SSH into instance
pm2 logs  # if using PM2
```

**Health check failing:**
1. Go to EB Console → Configuration → Health
2. Check application is listening on port 8080
3. Verify health check path is `/` or `/api/test`

**Environment variables not working:**
```bash
eb printenv  # View all env vars
eb setenv KEY="VALUE"  # Set env var
```

### Frontend Issues

**CloudFront serving old content:**
```bash
# Invalidate cache
aws cloudfront create-invalidation \
  --distribution-id YOUR_DIST_ID \
  --paths "/*"
```

**404 errors on refresh:**
- Verify error pages configured (403/404 → index.html)
- Check S3 bucket policy allows public read

**CORS errors:**
- Verify backend FRONTEND_URL matches your domain
- Check CloudFront is using HTTPS

### Database Connection

**MongoDB Atlas whitelist:**
1. Go to MongoDB Atlas → Network Access
2. Add IP: `0.0.0.0/0` (allow all) for AWS deployments
3. Or find EB instance IPs and whitelist them

---

## 📊 Monitoring & Scaling

### CloudWatch Monitoring

**Backend Metrics:**
- CPU Utilization
- Network In/Out
- Request Count
- Response Time

**Frontend Metrics:**
- CloudFront Requests
- Cache Hit Rate
- Error Rate

### Auto Scaling (EB)

```bash
# Configure auto-scaling
eb scale 2  # Set to 2 instances

# Or edit configuration
eb config
```

In `.ebextensions/autoscaling.config`:
```yaml
option_settings:
  aws:autoscaling:asg:
    MinSize: 1
    MaxSize: 4
  aws:autoscaling:trigger:
    MeasureName: CPUUtilization
    Statistic: Average
    Unit: Percent
    UpperThreshold: 80
    LowerThreshold: 20
```

---

## 💳 Cost Optimization Tips

1. **Use Free Tier**: First 12 months get 750 hrs EC2 t2.micro
2. **Reserved Instances**: Save 30-60% for long-term use
3. **CloudFront Price Class**: Use only required edge locations
4. **S3 Lifecycle**: Move old objects to cheaper storage
5. **Auto Scaling**: Scale down during low traffic
6. **Budget Alerts**: Set up billing alerts in AWS Billing

---

## 🔐 Security Best Practices

- [ ] Enable AWS WAF for DDoS protection
- [ ] Use Security Groups to restrict access
- [ ] Enable CloudFront HTTPS only
- [ ] Rotate IAM credentials regularly
- [ ] Enable CloudTrail for audit logs
- [ ] Use Parameter Store for secrets (instead of env vars)
- [ ] Enable S3 bucket versioning
- [ ] Set up backup for database

---

## 🚀 Deployment Checklist

### Backend
- [ ] EB CLI installed
- [ ] AWS credentials configured
- [ ] Application initialized (`eb init`)
- [ ] Environment created (`eb create`)
- [ ] Environment variables set
- [ ] Nginx configuration added
- [ ] HTTPS certificate configured
- [ ] Domain DNS configured

### Frontend
- [ ] Production build created
- [ ] S3 bucket created
- [ ] Bucket policy configured
- [ ] Files uploaded to S3
- [ ] CloudFront distribution created
- [ ] Error pages configured
- [ ] SSL certificate attached
- [ ] Custom domain configured

### Final
- [ ] Test user registration
- [ ] Test login/authentication
- [ ] Test image uploads
- [ ] Test all user roles (Student/Broker/Admin)
- [ ] Test map functionality
- [ ] Test chat/messaging
- [ ] Mobile responsiveness
- [ ] Performance testing

---

## 📞 Useful Commands

### EB CLI Commands
```bash
eb status          # View environment status
eb health          # View health status
eb logs            # View logs
eb ssh             # SSH into instance
eb deploy          # Deploy application
eb terminate       # Terminate environment
eb open            # Open app in browser
```

### AWS CLI Commands
```bash
aws s3 sync        # Sync files to S3
aws s3 ls          # List S3 buckets
aws cloudfront create-invalidation  # Clear CDN cache
aws elasticbeanstalk describe-environments  # List EB envs
```

---

## 🎉 Your AWS Deployment is Complete!

**Access your application:**
- Frontend: `https://studenthelper.com`
- Backend API: `https://api.studenthelper.com`
- CloudFront: `https://d1234abcd.cloudfront.net`

**Monitoring:**
- [AWS Console](https://console.aws.amazon.com/)
- [CloudWatch Dashboard](https://console.aws.amazon.com/cloudwatch/)
- [EB Console](https://console.aws.amazon.com/elasticbeanstalk/)

---

## 📚 Additional Resources

- [AWS Elastic Beanstalk Docs](https://docs.aws.amazon.com/elasticbeanstalk/)
- [AWS S3 Static Hosting](https://docs.aws.amazon.com/AmazonS3/latest/userguide/WebsiteHosting.html)
- [CloudFront Docs](https://docs.aws.amazon.com/cloudfront/)
- [AWS Free Tier](https://aws.amazon.com/free/)

Good luck with your AWS deployment! 🚀
