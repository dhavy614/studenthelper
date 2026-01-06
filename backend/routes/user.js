/**
 * User Profile Routes
 */

import express from 'express'
import {
  getUserProfile,
  updateUserProfile,
  getUserById
} from '../controllers/userController.js'
import auth from '../middleware/auth.js'

const router = express.Router()

// Public route
router.get('/:id', getUserById)  // GET /api/user/:id - Get public user info

// Protected routes (require authentication)
router.get('/profile/me', auth, getUserProfile)  // GET /api/user/profile/me
router.put('/profile/me', auth, updateUserProfile)  // PUT /api/user/profile/me

export default router

