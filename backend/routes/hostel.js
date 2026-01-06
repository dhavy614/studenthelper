/**
 * Hostel Routes
 */

import express from 'express'
import {
  getAllHostels,
  getHostelById,
  createHostel,
  updateHostel,
  deleteHostel,
  getMyHostels,
  updateHostelStatus
} from '../controllers/hostelController.js'
import auth, { requireRole } from '../middleware/auth.js'
import { uploadHostelMedia } from '../middleware/multer.js'

const router = express.Router()

// Public routes
router.get('/', getAllHostels)           // GET /api/hostel - Get all hostels

// Protected routes (require authentication + hostelAdmin role)
// IMPORTANT: Place specific routes BEFORE parameterized routes to avoid route conflicts
// The order matters! Express matches routes in the order they're defined.
router.get('/my-hostels', auth, requireRole('hostelAdmin'), getMyHostels)  // GET /api/hostel/my-hostels

// POST route (no parameter, safe to place here)
router.post('/', auth, requireRole('hostelAdmin'), uploadHostelMedia, createHostel)  // POST /api/hostel

// Parameterized routes (MUST come after all specific routes)
// These will match any string, so they must be last
router.get('/:id', getHostelById)        // GET /api/hostel/:id - Get single hostel
router.put('/:id', auth, requireRole('hostelAdmin'), uploadHostelMedia, updateHostel)  // PUT /api/hostel/:id
router.patch('/:id/status', auth, requireRole('hostelAdmin'), updateHostelStatus)  // PATCH /api/hostel/:id/status
router.delete('/:id', auth, requireRole('hostelAdmin'), deleteHostel)  // DELETE /api/hostel/:id

export default router

