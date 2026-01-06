# Dockerfile for Node.js Backend
FROM node:18-alpine

# Set working directory
WORKDIR /app

# Copy package files
COPY package*.json ./

# Install production dependencies only
RUN npm ci --only=production

# Copy application code
COPY . .

# Expose port (Render uses PORT env variable)
EXPOSE 5000

# Start the application
CMD ["npm", "start"]
