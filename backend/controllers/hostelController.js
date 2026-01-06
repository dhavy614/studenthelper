/**
 * Hostel Controller
 * 
 * Handles all hostel-related operations
 */

import Hostel from '../models/Hostel.js'
import { uploadImages, uploadVideos } from '../middleware/upload.js'
import mongoose from 'mongoose'

/**
 * Get all hostels
 * 
 * Query params:
 * - city: Filter by city
 * - gender: Filter by gender (boys, girls, both)
 * - minFees, maxFees: Price range
 * - facilities: Comma-separated list (mess, wifi, laundry, gym, etc.)
 * - status: Filter by status
 * - search: Search in name or location
 */
export const getAllHostels = async (req, res) => {
  try {
    const {
      city,
      gender,
      minFees,
      maxFees,
      facilities,
      status,
      search
    } = req.query

    const filter = {
      status: { $in: ['active', 'full'] } // Only show active or full hostels
    }

    if (city) filter.city = city
    if (gender) filter.gender = gender
    if (status) filter.status = status

    // Price range
    if (minFees || maxFees) {
      filter.fees = {}
      if (minFees) filter.fees.$gte = Number(minFees)
      if (maxFees) filter.fees.$lte = Number(maxFees)
    }

    // Facilities filter
    if (facilities) {
      const facilityList = facilities.split(',')
      const facilityFilter = {}
      facilityList.forEach(facility => {
        const trimmed = facility.trim()
        if (['mess', 'wifi', 'laundry', 'gym', 'library', 'parking', 'security', 'powerBackup', 'waterSupply'].includes(trimmed)) {
          facilityFilter[`facilities.${trimmed}`] = true
        }
      })
      if (Object.keys(facilityFilter).length > 0) {
        Object.assign(filter, facilityFilter)
      }
    }

    // Search
    if (search) {
      filter.$or = [
        { name: { $regex: search, $options: 'i' } },
        { location: { $regex: search, $options: 'i' } },
        { address: { $regex: search, $options: 'i' } }
      ]
    }

    const hostels = await Hostel.find(filter)
      .populate('admin', 'name email phoneNumber')
      .sort({ createdAt: -1 })

    res.json({
      success: true,
      count: hostels.length,
      hostels
    })
  } catch (error) {
    console.error('Error fetching hostels:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Get single hostel by ID
 */
export const getHostelById = async (req, res) => {
  try {
    const { id } = req.params

    // Safeguard: If somehow "my-hostels" or other special routes get here, return 404
    if (id === 'my-hostels' || id === 'my-pgs' || !mongoose.Types.ObjectId.isValid(id)) {
      return res.status(404).json({
        success: false,
        message: 'Hostel not found'
      })
    }

    const hostel = await Hostel.findById(id)
      .populate('admin', 'name email phoneNumber')

    if (!hostel) {
      return res.status(404).json({
        success: false,
        message: 'Hostel not found'
      })
    }

    res.json({
      success: true,
      hostel
    })
  } catch (error) {
    console.error('Error fetching hostel:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Create new hostel (Hostel Admin only)
 */
export const createHostel = async (req, res) => {
  try {
    let imageUrls = []
    let videoUrls = []
    const roomTypeImages = {
      single: [],
      double: [],
      triple: [],
      quad: []
    }

    // Upload images
    if (req.files?.images && req.files.images.length > 0) {
      imageUrls = await uploadImages(req.files.images)
    }

    // Upload videos
    if (req.files?.videos && req.files.videos.length > 0) {
      videoUrls = await uploadVideos(req.files.videos)
    }

    // Handle room type images (if provided)
    if (req.files) {
      for (const roomType of ['single', 'double', 'triple', 'quad']) {
        if (req.files[`roomType_${roomType}`] && req.files[`roomType_${roomType}`].length > 0) {
          roomTypeImages[roomType] = await uploadImages(req.files[`roomType_${roomType}`])
        }
      }
    }

    // Parse coordinates
    let coordinates = null
    if (req.body.coordinates) {
      if (typeof req.body.coordinates === 'string') {
        coordinates = JSON.parse(req.body.coordinates)
      } else {
        coordinates = req.body.coordinates
      }
    } else if (req.body['coordinates[lat]'] && req.body['coordinates[lng]']) {
      coordinates = {
        lat: parseFloat(req.body['coordinates[lat]']),
        lng: parseFloat(req.body['coordinates[lng]'])
      }
    }

    if (!coordinates || !coordinates.lat || !coordinates.lng) {
      return res.status(400).json({
        success: false,
        message: 'Hostel location coordinates are required'
      })
    }

    // Parse facilities
    const facilities = {}
    const facilityFields = ['mess', 'wifi', 'laundry', 'gym', 'library', 'parking', 'security', 'powerBackup', 'waterSupply']
    facilityFields.forEach(field => {
      facilities[field] = req.body[`facilities[${field}]`] === 'true' || req.body[`facilities.${field}`] === 'true'
    })

    const hostelData = {
      name: req.body.name,
      location: req.body.location,
      city: req.body.city,
      address: req.body.address,
      gender: req.body.gender,
      totalRooms: Number(req.body.totalRooms),
      availableRooms: Number(req.body.availableRooms),
      fees: Number(req.body.fees),
      feesPeriod: req.body.feesPeriod || 'monthly',
      facilities,
      description: req.body.description,
      rules: req.body.rules,
      coordinates: {
        lat: parseFloat(coordinates.lat),
        lng: parseFloat(coordinates.lng)
      },
      images: imageUrls,
      videos: videoUrls,
      roomTypeImages,
      admin: req.userId,
      contactNumber: req.body.contactNumber,
      contactEmail: req.body.contactEmail,
      status: 'active'
    }

    const hostel = await Hostel.create(hostelData)
    await hostel.populate('admin', 'name email phoneNumber')

    res.status(201).json({
      success: true,
      message: 'Hostel created successfully',
      hostel
    })
  } catch (error) {
    console.error('Error creating hostel:', error)
    res.status(500).json({
      success: false,
      message: 'Error creating hostel',
      error: error.message
    })
  }
}

/**
 * Update hostel (Hostel Admin only, owner only)
 */
export const updateHostel = async (req, res) => {
  try {
    const { id } = req.params

    if (!mongoose.Types.ObjectId.isValid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid hostel ID format'
      })
    }

    let hostel = await Hostel.findById(id)
    if (!hostel) {
      return res.status(404).json({
        success: false,
        message: 'Hostel not found'
      })
    }

    if (hostel.admin.toString() !== req.userId) {
      return res.status(403).json({
        success: false,
        message: 'Not authorized to update this hostel'
      })
    }

    // Handle file uploads
    let imageUrls = hostel.images || []
    let videoUrls = hostel.videos || []
    let roomTypeImages = hostel.roomTypeImages || { single: [], double: [], triple: [], quad: [] }

    if (req.files?.images && req.files.images.length > 0) {
      imageUrls = await uploadImages(req.files.images)
    }

    if (req.files?.videos && req.files.videos.length > 0) {
      videoUrls = await uploadVideos(req.files.videos)
    }

    // Handle room type images
    if (req.files) {
      for (const roomType of ['single', 'double', 'triple', 'quad']) {
        if (req.files[`roomType_${roomType}`] && req.files[`roomType_${roomType}`].length > 0) {
          roomTypeImages[roomType] = await uploadImages(req.files[`roomType_${roomType}`])
        }
      }
    }

    // Parse facilities
    const facilities = hostel.facilities || {}
    const facilityFields = ['mess', 'wifi', 'laundry', 'gym', 'library', 'parking', 'security', 'powerBackup', 'waterSupply']
    facilityFields.forEach(field => {
      if (req.body[`facilities[${field}]`] !== undefined) {
        facilities[field] = req.body[`facilities[${field}]`] === 'true'
      }
    })

    // Update data
    const updateData = {
      name: req.body.name || hostel.name,
      location: req.body.location || hostel.location,
      city: req.body.city || hostel.city,
      address: req.body.address || hostel.address,
      gender: req.body.gender || hostel.gender,
      totalRooms: req.body.totalRooms ? Number(req.body.totalRooms) : hostel.totalRooms,
      availableRooms: req.body.availableRooms ? Number(req.body.availableRooms) : hostel.availableRooms,
      fees: req.body.fees ? Number(req.body.fees) : hostel.fees,
      feesPeriod: req.body.feesPeriod || hostel.feesPeriod,
      facilities,
      description: req.body.description || hostel.description,
      rules: req.body.rules || hostel.rules,
      images: imageUrls,
      videos: videoUrls,
      roomTypeImages,
      contactNumber: req.body.contactNumber || hostel.contactNumber,
      contactEmail: req.body.contactEmail || hostel.contactEmail
    }

    // Update coordinates if provided
    if (req.body.coordinates || (req.body['coordinates[lat]'] && req.body['coordinates[lng]'])) {
      let coordinates = req.body.coordinates
      if (typeof coordinates === 'string') {
        coordinates = JSON.parse(coordinates)
      } else if (req.body['coordinates[lat]'] && req.body['coordinates[lng]']) {
        coordinates = {
          lat: parseFloat(req.body['coordinates[lat]']),
          lng: parseFloat(req.body['coordinates[lng]'])
        }
      }
      if (coordinates && coordinates.lat && coordinates.lng) {
        updateData.coordinates = {
          lat: parseFloat(coordinates.lat),
          lng: parseFloat(coordinates.lng)
        }
      }
    }

    hostel = await Hostel.findByIdAndUpdate(id, updateData, { new: true, runValidators: true })
      .populate('admin', 'name email phoneNumber')

    res.json({
      success: true,
      message: 'Hostel updated successfully',
      hostel
    })
  } catch (error) {
    console.error('Error updating hostel:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Delete hostel (Hostel Admin only, owner only)
 */
export const deleteHostel = async (req, res) => {
  try {
    const { id } = req.params

    if (!mongoose.Types.ObjectId.isValid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid hostel ID format'
      })
    }

    const hostel = await Hostel.findById(id)
    if (!hostel) {
      return res.status(404).json({
        success: false,
        message: 'Hostel not found'
      })
    }

    if (hostel.admin.toString() !== req.userId) {
      return res.status(403).json({
        success: false,
        message: 'Not authorized to delete this hostel'
      })
    }

    await Hostel.findByIdAndDelete(id)

    res.json({
      success: true,
      message: 'Hostel deleted successfully'
    })
  } catch (error) {
    console.error('Error deleting hostel:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Get hostels created by authenticated admin
 */
export const getMyHostels = async (req, res) => {
  try {
    const hostels = await Hostel.find({ admin: req.userId })
      .populate('admin', 'name email phoneNumber')
      .sort({ createdAt: -1 })

    res.json({
      success: true,
      count: hostels.length,
      hostels
    })
  } catch (error) {
    console.error('Error fetching my hostels:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Update hostel status
 */
export const updateHostelStatus = async (req, res) => {
  try {
    const { id } = req.params
    const { status, availableRooms } = req.body

    if (!mongoose.Types.ObjectId.isValid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid hostel ID format'
      })
    }

    if (!['active', 'inactive', 'full'].includes(status)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid status provided'
      })
    }

    let hostel = await Hostel.findById(id)
    if (!hostel) {
      return res.status(404).json({
        success: false,
        message: 'Hostel not found'
      })
    }

    if (hostel.admin.toString() !== req.userId) {
      return res.status(403).json({
        success: false,
        message: 'Not authorized to update this hostel status'
      })
    }

    const updateData = { status }
    if (availableRooms !== undefined) {
      updateData.availableRooms = Number(availableRooms)
    }

    hostel = await Hostel.findByIdAndUpdate(id, updateData, { new: true, runValidators: true })
      .populate('admin', 'name email phoneNumber')

    res.json({
      success: true,
      message: `Hostel status updated to ${status}`,
      hostel
    })
  } catch (error) {
    console.error('Error updating hostel status:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

