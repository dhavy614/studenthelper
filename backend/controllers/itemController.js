/**
 * Marketplace Item Controller
 * 
 * Handles all marketplace item operations
 */

import Item from '../models/Item.js'
import { uploadImages } from '../middleware/upload.js'
import mongoose from 'mongoose'

/**
 * Get all items
 * 
 * Query params:
 * - city: Filter by city
 * - category: Filter by category
 * - minPrice, maxPrice: Price range
 * - condition: Filter by condition
 * - status: Filter by status (default: available)
 * - search: Search in title or description
 */
export const getAllItems = async (req, res) => {
  try {
    const {
      city,
      category,
      minPrice,
      maxPrice,
      condition,
      status,
      search
    } = req.query

    const filter = {
      status: status || 'available' // Only show available items by default
    }

    if (city) filter.city = city
    if (category) filter.category = category
    if (condition) filter.condition = condition

    // Price range
    if (minPrice || maxPrice) {
      filter.price = {}
      if (minPrice) filter.price.$gte = Number(minPrice)
      if (maxPrice) filter.price.$lte = Number(maxPrice)
    }

    // Search
    if (search) {
      filter.$or = [
        { title: { $regex: search, $options: 'i' } },
        { description: { $regex: search, $options: 'i' } }
      ]
    }

    const items = await Item.find(filter)
      .populate('seller', 'name email phoneNumber city')
      .sort({ createdAt: -1 })

    res.json({
      success: true,
      count: items.length,
      items
    })
  } catch (error) {
    console.error('Error fetching items:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Get single item by ID
 */
export const getItemById = async (req, res) => {
  try {
    const { id } = req.params

    if (!mongoose.Types.ObjectId.isValid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid item ID format'
      })
    }

    const item = await Item.findById(id)
      .populate('seller', 'name email phoneNumber city')

    if (!item) {
      return res.status(404).json({
        success: false,
        message: 'Item not found'
      })
    }

    res.json({
      success: true,
      item
    })
  } catch (error) {
    console.error('Error fetching item:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Create new item (Student only)
 */
export const createItem = async (req, res) => {
  try {
    let imageUrls = []

    // Upload images
    if (req.files?.images && req.files.images.length > 0) {
      imageUrls = await uploadImages(req.files.images)
    }

    const itemData = {
      title: req.body.title,
      description: req.body.description,
      category: req.body.category,
      subcategory: req.body.subcategory,
      price: Number(req.body.price),
      negotiable: req.body.negotiable === 'true',
      condition: req.body.condition,
      city: req.body.city,
      location: req.body.location,
      images: imageUrls,
      seller: req.userId,
      brand: req.body.brand,
      model: req.body.model,
      year: req.body.year ? Number(req.body.year) : undefined,
      contactMethod: req.body.contactMethod || 'chat',
      status: 'available'
    }

    const item = await Item.create(itemData)
    await item.populate('seller', 'name email phoneNumber city')

    res.status(201).json({
      success: true,
      message: 'Item created successfully',
      item
    })
  } catch (error) {
    console.error('Error creating item:', error)
    res.status(500).json({
      success: false,
      message: 'Error creating item',
      error: error.message
    })
  }
}

/**
 * Update item (Student only, owner only)
 */
export const updateItem = async (req, res) => {
  try {
    const { id } = req.params

    if (!mongoose.Types.ObjectId.isValid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid item ID format'
      })
    }

    let item = await Item.findById(id)
    if (!item) {
      return res.status(404).json({
        success: false,
        message: 'Item not found'
      })
    }

    if (item.seller.toString() !== req.userId) {
      return res.status(403).json({
        success: false,
        message: 'Not authorized to update this item'
      })
    }

    // Handle image uploads
    let imageUrls = item.images || []
    
    // If existing images are provided, keep them
    if (req.body.existingImages) {
      const existingImages = Array.isArray(req.body.existingImages) 
        ? req.body.existingImages 
        : [req.body.existingImages]
      imageUrls = existingImages.filter(img => img && img.trim() !== '')
    }
    
    // Add new images if provided
    if (req.files?.images && req.files.images.length > 0) {
      const newImageUrls = await uploadImages(req.files.images)
      imageUrls = [...imageUrls, ...newImageUrls]
    }

    const updateData = {
      title: req.body.title || item.title,
      description: req.body.description || item.description,
      category: req.body.category || item.category,
      subcategory: req.body.subcategory || item.subcategory,
      price: req.body.price ? Number(req.body.price) : item.price,
      negotiable: req.body.negotiable !== undefined ? req.body.negotiable === 'true' : item.negotiable,
      condition: req.body.condition || item.condition,
      city: req.body.city || item.city,
      location: req.body.location || item.location,
      images: imageUrls,
      brand: req.body.brand || item.brand,
      model: req.body.model || item.model,
      year: req.body.year ? Number(req.body.year) : item.year,
      contactMethod: req.body.contactMethod || item.contactMethod
    }

    item = await Item.findByIdAndUpdate(id, updateData, { new: true, runValidators: true })
      .populate('seller', 'name email phoneNumber city')

    res.json({
      success: true,
      message: 'Item updated successfully',
      item
    })
  } catch (error) {
    console.error('Error updating item:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Delete item (Student only, owner only)
 */
export const deleteItem = async (req, res) => {
  try {
    const { id } = req.params

    if (!mongoose.Types.ObjectId.isValid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid item ID format'
      })
    }

    const item = await Item.findById(id)
    if (!item) {
      return res.status(404).json({
        success: false,
        message: 'Item not found'
      })
    }

    if (item.seller.toString() !== req.userId) {
      return res.status(403).json({
        success: false,
        message: 'Not authorized to delete this item'
      })
    }

    await Item.findByIdAndDelete(id)

    res.json({
      success: true,
      message: 'Item deleted successfully'
    })
  } catch (error) {
    console.error('Error deleting item:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Get items posted by authenticated student
 */
export const getMyItems = async (req, res) => {
  try {
    const items = await Item.find({ seller: req.userId })
      .populate('seller', 'name email phoneNumber city')
      .sort({ createdAt: -1 })

    res.json({
      success: true,
      count: items.length,
      items
    })
  } catch (error) {
    console.error('Error fetching my items:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Update item status
 */
export const updateItemStatus = async (req, res) => {
  try {
    const { id } = req.params
    const { status } = req.body

    if (!mongoose.Types.ObjectId.isValid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid item ID format'
      })
    }

    if (!['available', 'sold', 'reserved'].includes(status)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid status provided'
      })
    }

    let item = await Item.findById(id)
    if (!item) {
      return res.status(404).json({
        success: false,
        message: 'Item not found'
      })
    }

    if (item.seller.toString() !== req.userId) {
      return res.status(403).json({
        success: false,
        message: 'Not authorized to update this item status'
      })
    }

    item = await Item.findByIdAndUpdate(id, { status }, { new: true, runValidators: true })
      .populate('seller', 'name email phoneNumber city')

    res.json({
      success: true,
      message: `Item status updated to ${status}`,
      item
    })
  } catch (error) {
    console.error('Error updating item status:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

