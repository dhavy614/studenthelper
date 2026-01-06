/**
 * Marketplace Item Model
 * 
 * Stores items for sale in the marketplace (books, electronics, etc.)
 */

import mongoose from 'mongoose'

const itemSchema = new mongoose.Schema({
  // Basic Information
  title: {
    type: String,
    required: [true, 'Title is required'],
    trim: true
  },
  description: {
    type: String,
    required: [true, 'Description is required'],
    trim: true
  },
  
  // Category
  category: {
    type: String,
    required: [true, 'Category is required'],
    enum: {
      values: ['books', 'electronics', 'furniture', 'clothing', 'other'],
      message: 'Category must be books, electronics, furniture, clothing, or other'
    }
  },
  
  // Subcategory (optional, for more specific categorization)
  subcategory: {
    type: String,
    trim: true
  },
  
  // Pricing
  price: {
    type: Number,
    required: [true, 'Price is required'],
    min: 0
  },
  negotiable: {
    type: Boolean,
    default: false
  },
  
  // Condition
  condition: {
    type: String,
    required: [true, 'Condition is required'],
    enum: {
      values: ['new', 'like-new', 'good', 'fair', 'poor'],
      message: 'Condition must be new, like-new, good, fair, or poor'
    }
  },
  
  // Location
  city: {
    type: String,
    required: [true, 'City is required'],
    trim: true
  },
  location: {
    type: String,
    trim: true
  },
  
  // Media
  images: [String], // Cloudinary URLs
  
  // Seller (Student who posted this item)
  seller: {
    type: mongoose.Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  
  // Status
  status: {
    type: String,
    enum: ['available', 'sold', 'reserved'],
    default: 'available'
  },
  
  // Additional Info
  brand: {
    type: String,
    trim: true
  },
  model: {
    type: String,
    trim: true
  },
  year: {
    type: Number,
    min: 1900,
    max: new Date().getFullYear() + 1
  },
  
  // Contact preference
  contactMethod: {
    type: String,
    enum: ['chat', 'phone', 'both'],
    default: 'chat'
  }
}, {
  timestamps: true
})

// Indexes
itemSchema.index({ city: 1 })
itemSchema.index({ category: 1 })
itemSchema.index({ status: 1 })
itemSchema.index({ seller: 1 })
itemSchema.index({ title: 'text', description: 'text' }) // Text search

const Item = mongoose.model('Item', itemSchema)

export default Item

