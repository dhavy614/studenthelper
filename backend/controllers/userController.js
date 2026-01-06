/**
 * User Controller
 * 
 * Handles user profile operations
 */

import User from '../models/User.js'
import mongoose from 'mongoose'

/**
 * Get user profile
 */
export const getUserProfile = async (req, res) => {
  try {
    const user = await User.findById(req.userId)
      .select('-password')

    if (!user) {
      return res.status(404).json({
        success: false,
        message: 'User not found'
      })
    }

    res.json({
      success: true,
      user
    })
  } catch (error) {
    console.error('Error fetching user profile:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Update user profile
 */
export const updateUserProfile = async (req, res) => {
  try {
    const { name, phoneNumber, city, collegeName, collegeLocation } = req.body

    const user = await User.findById(req.userId)
    if (!user) {
      return res.status(404).json({
        success: false,
        message: 'User not found'
      })
    }

    // Update allowed fields
    if (name) user.name = name.trim()
    if (phoneNumber) {
      const cleanPhone = phoneNumber.replace(/\D/g, '')
      if (cleanPhone.length === 10) {
        user.phoneNumber = cleanPhone
      } else {
        return res.status(400).json({
          success: false,
          message: 'Phone number must be exactly 10 digits'
        })
      }
    }
    if (city) user.city = city.trim()
    
    // Update college info for students
    if (user.role === 'student') {
      if (collegeName) user.collegeName = collegeName.trim()
      
      if (collegeLocation && collegeLocation.coordinates) {
        user.collegeLocation = {
          coordinates: {
            lat: parseFloat(collegeLocation.coordinates.lat),
            lng: parseFloat(collegeLocation.coordinates.lng)
          }
        }
      }
    }

    await user.save()

    // Remove password from response
    const userResponse = user.toObject()
    delete userResponse.password

    res.json({
      success: true,
      message: 'Profile updated successfully',
      user: userResponse
    })
  } catch (error) {
    console.error('Error updating user profile:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Get user by ID (public info only)
 */
export const getUserById = async (req, res) => {
  try {
    const { id } = req.params

    if (!mongoose.Types.ObjectId.isValid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid user ID format'
      })
    }

    const user = await User.findById(id)
      .select('name email role city collegeName')

    if (!user) {
      return res.status(404).json({
        success: false,
        message: 'User not found'
      })
    }

    res.json({
      success: true,
      user
    })
  } catch (error) {
    console.error('Error fetching user:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

