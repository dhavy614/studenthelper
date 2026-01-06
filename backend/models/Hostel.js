/**
 * Hostel Model
 * 
 * Stores hostel information for hostel admins
 */

import mongoose from 'mongoose'

const hostelSchema = new mongoose.Schema({
  // Basic Information
  name: {
    type: String,
    required: [true, 'Hostel name is required'],
    trim: true
  },
  location: {
    type: String,
    required: [true, 'Location is required'],
    trim: true
  },
  city: {
    type: String,
    required: [true, 'City is required'],
    trim: true
  },
  address: {
    type: String,
    trim: true
  },
  
  // Hostel Type
  gender: {
    type: String,
    required: [true, 'Gender type is required'],
    enum: {
      values: ['boys', 'girls', 'both'],
      message: 'Gender must be boys, girls, or both'
    }
  },
  
  // Capacity & Availability
  totalRooms: {
    type: Number,
    required: [true, 'Total rooms is required'],
    min: 1
  },
  availableRooms: {
    type: Number,
    required: [true, 'Available rooms is required'],
    min: 0,
    validate: {
      validator: function(value) {
        return value <= this.totalRooms
      },
      message: 'Available rooms cannot exceed total rooms'
    }
  },
  
  // Pricing
  fees: {
    type: Number,
    required: [true, 'Fees is required'],
    min: 0
  },
  feesPeriod: {
    type: String,
    enum: ['monthly', 'yearly', 'semester'],
    default: 'monthly'
  },
  
  // Facilities (included in fees)
  facilities: {
    mess: { type: Boolean, default: false },
    wifi: { type: Boolean, default: false },
    laundry: { type: Boolean, default: false },
    gym: { type: Boolean, default: false },
    library: { type: Boolean, default: false },
    parking: { type: Boolean, default: false },
    security: { type: Boolean, default: false },
    powerBackup: { type: Boolean, default: false },
    waterSupply: { type: Boolean, default: false }
  },
  
  // Additional Info
  description: {
    type: String,
    trim: true
  },
  rules: {
    type: String,
    trim: true
  },
  
  // Location (for map)
  coordinates: {
    lat: { type: Number, required: true },
    lng: { type: Number, required: true }
  },
  
  // Media
  images: [String], // Cloudinary URLs
  videos: [String], // Cloudinary URLs
  
  // Room Type Images (different room types)
  roomTypeImages: {
    single: [String],
    double: [String],
    triple: [String],
    quad: [String]
  },
  
  // Owner (Hostel Admin who created this)
  admin: {
    type: mongoose.Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  
  // Status
  status: {
    type: String,
    enum: ['active', 'inactive', 'full'],
    default: 'active'
  },
  
  // Contact Info
  contactNumber: {
    type: String,
    trim: true
  },
  contactEmail: {
    type: String,
    trim: true,
    lowercase: true
  }
}, {
  timestamps: true // Adds createdAt and updatedAt
})

// Indexes for faster queries
hostelSchema.index({ city: 1 })
hostelSchema.index({ gender: 1 })
hostelSchema.index({ status: 1 })
hostelSchema.index({ admin: 1 })

const Hostel = mongoose.model('Hostel', hostelSchema)

export default Hostel

