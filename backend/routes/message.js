/**
 * Message/Chat Routes
 */

import express from 'express'
import {
  getConversations,
  getMessages,
  sendMessage,
  markAsRead,
  getUnreadCount
} from '../controllers/messageController.js'
import auth from '../middleware/auth.js'

const router = express.Router()

// All routes require authentication
router.get('/conversations', auth, getConversations)  // GET /api/message/conversations
router.get('/unread-count', auth, getUnreadCount)  // GET /api/message/unread-count
router.get('/:userId', auth, getMessages)  // GET /api/message/:userId - Get messages with specific user
router.post('/', auth, sendMessage)  // POST /api/message - Send message
router.patch('/:messageId/read', auth, markAsRead)  // PATCH /api/message/:messageId/read

export default router

