/**
 * STEP 1: Basic Server Setup
 * 
 * This is the simplest possible Express server.
 * We'll add more features step by step.
 */

import express from 'express'
import cors from 'cors'
import dotenv from 'dotenv'
import connectDB from './config/db.js'

// Import Routes
import authRoutes from './routes/auth.js'
import pgRoutes from './routes/pg.js'
import hostelRoutes from './routes/hostel.js'
import itemRoutes from './routes/item.js'
import messageRoutes from './routes/message.js'
import userRoutes from './routes/user.js'
import distanceRoutes from './routes/distance.js'

// Load environment variables from .env file
dotenv.config()

// Create Express app
const app = express()

// Connect to MongoDB Atlas (cloud database)
// This is async, but we don't wait for it - server will start anyway
// If connection fails, it will exit the process
connectDB()

// Middleware
app.use(cors({
  origin: process.env.FRONTEND_URL || 'http://localhost:3000',
  credentials: true
}))
app.use(express.json()) // Parse JSON request bodies

// Routes
app.use('/api/auth', authRoutes)      // Authentication routes
app.use('/api/pg', pgRoutes)           // PG routes
app.use('/api/hostel', hostelRoutes)  // Hostel routes
app.use('/api/item', itemRoutes)       // Marketplace item routes
app.use('/api/message', messageRoutes) // Chat/message routes
app.use('/api/user', userRoutes)      // User profile routes
app.use('/api/distance', distanceRoutes) // Distance calculation routes

// Health check
app.get('/api/health', (req, res) => {
  res.json({ 
    status: 'OK', 
    message: 'Student Helper API is running',
    apis: {
      auth: '/api/auth',
      pg: '/api/pg',
      hostel: '/api/hostel',
      item: '/api/item',
      message: '/api/message',
      user: '/api/user',
      distance: '/api/distance'
    },
    timestamp: new Date().toISOString()
  })
})

// Start server
const PORT = process.env.PORT || 5000
app.listen(PORT, () => {
  console.log(`🚀 Server running on port ${PORT}`)
  console.log(`📡 API URL: http://localhost:${PORT}`)
  console.log(`\n✅ Available APIs:`)
  console.log(`   🔐 Auth:    http://localhost:${PORT}/api/auth`)
  console.log(`   🏠 PG:      http://localhost:${PORT}/api/pg`)
  console.log(`   🏫 Hostel: http://localhost:${PORT}/api/hostel`)
  console.log(`   🛒 Item:   http://localhost:${PORT}/api/item`)
  console.log(`   💬 Message: http://localhost:${PORT}/api/message`)
  console.log(`   👤 User:    http://localhost:${PORT}/api/user`)
  console.log(`   📏 Distance: http://localhost:${PORT}/api/distance`)
  console.log(`\n📚 Documentation:`)
  console.log(`   - Authentication: backend/AUTHENTICATION_EXPLAINED.md`)
  console.log(`   - PG API: backend/COMPLETE_PG_API.md`)
  console.log(`   - Full API: backend/COMPLETE_API_DOCUMENTATION.md`)
})

