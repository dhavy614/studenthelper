/**
 * Marketplace Item Routes
 */

import express from 'express'
import {
  getAllItems,
  getItemById,
  createItem,
  updateItem,
  deleteItem,
  getMyItems,
  updateItemStatus
} from '../controllers/itemController.js'
import auth, { requireRole } from '../middleware/auth.js'
import { uploadItemMedia } from '../middleware/multer.js'

const router = express.Router()

// Public routes
router.get('/', getAllItems)           // GET /api/item - Get all items

// Protected routes (require authentication + student role)
// IMPORTANT: Place specific routes BEFORE parameterized routes to avoid route conflicts
router.get('/my-items', auth, requireRole('student'), getMyItems)  // GET /api/item/my-items
router.post('/', auth, requireRole('student'), uploadItemMedia, createItem)  // POST /api/item

// Parameterized routes (MUST come after all specific routes)
router.get('/:id', getItemById)        // GET /api/item/:id - Get single item
router.put('/:id', auth, requireRole('student'), uploadItemMedia, updateItem)  // PUT /api/item/:id
router.patch('/:id/status', auth, requireRole('student'), updateItemStatus)  // PATCH /api/item/:id/status
router.delete('/:id', auth, requireRole('student'), deleteItem)  // DELETE /api/item/:id

export default router

