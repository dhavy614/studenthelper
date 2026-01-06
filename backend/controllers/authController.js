/**
 * STEP 2: Authentication Controller
 * 
 * Handles user registration (signup) and login.
 * 
 * Functions:
 * - signup: Create new user account
 * - login: Authenticate user and return token
 */

import User from '../models/User.js'
import jwt from 'jsonwebtoken'

// Generate JWT Token
// JWT = JSON Web Token (like a temporary ID card)
const generateToken = (userId) => {
  return jwt.sign(
    { userId }, // Data stored in token (user ID)
    process.env.JWT_SECRET || 'your-secret-key-change-in-production', // Secret key
    { expiresIn: '20d' } // Token expires in 20 days
  )
}

/**
 * Signup - Create new user account
 * 
 * Endpoint: POST /api/auth/signup
 * Body: { name, email, password, phoneNumber, city, role, collegeName? }
 */
export const signup = async (req, res) => {
  try {
    const { name, email, password, phoneNumber, city, role, collegeName } = req.body

    console.log('📝 Signup attempt:', { name, email, role, city })

    // Validation - Check required fields
    if (!name || !email || !password || !phoneNumber || !city || !role) {
      return res.status(400).json({
        success: false,
        message: 'Please provide all required fields',
        missing: {
          name: !name,
          email: !email,
          password: !password,
          phoneNumber: !phoneNumber,
          city: !city,
          role: !role
        }
      })
    }

    // Check if user already exists
    const existingUser = await User.findOne({ email: email.toLowerCase() })
    if (existingUser) {
      console.log('❌ User already exists:', email)
      return res.status(400).json({
        success: false,
        message: 'User with this email already exists'
      })
    }

    // Normalize role: handle various input formats
    let normalizedRole = role
    if (typeof role === 'string') {
      // Remove spaces and convert to handle "Hostel Admin" -> "hostelAdmin"
      const cleanedRole = role.replace(/\s+/g, '').toLowerCase()
      
      if (cleanedRole === 'student') {
        normalizedRole = 'student'
      } else if (cleanedRole === 'broker') {
        normalizedRole = 'broker'
      } else if (cleanedRole === 'hosteladmin') {
        normalizedRole = 'hostelAdmin' // Convert to camelCase
      } else if (role === 'hostelAdmin') {
        // Already in correct format
        normalizedRole = 'hostelAdmin'
      } else {
        // Try original value if it matches valid roles
        if (role === 'student' || role === 'broker' || role === 'hostelAdmin') {
          normalizedRole = role
        }
      }
    }

    console.log('🔍 Role normalization:', { original: role, type: typeof role, normalized: normalizedRole })

    // Validate role
    const validRoles = ['student', 'broker', 'hostelAdmin']
    if (!validRoles.includes(normalizedRole)) {
      console.error('❌ Invalid role:', { received: role, normalized: normalizedRole, validRoles })
      return res.status(400).json({
        success: false,
        message: `Role must be student, broker, or hostelAdmin. Received: "${role}" (normalized: "${normalizedRole}")`
      })
    }

    // Validate student has college name (only for students)
    if (normalizedRole === 'student' && !collegeName) {
      return res.status(400).json({
        success: false,
        message: 'College name is required for students'
      })
    }
    
    // Hostel Admin and Broker don't need college name
    if ((normalizedRole === 'hostelAdmin' || normalizedRole === 'broker') && collegeName) {
      // Remove collegeName if provided for non-students (optional cleanup)
      // This is fine, we just won't use it
    }

    // Prepare user data
    // Clean phone number (remove spaces, dashes, etc.)
    const cleanPhoneNumber = phoneNumber.replace(/\D/g, '')
    
    if (cleanPhoneNumber.length !== 10) {
      return res.status(400).json({
        success: false,
        message: 'Phone number must be exactly 10 digits'
      })
    }

    const userData = {
      name: name.trim(),
      email: email.toLowerCase().trim(),
      password, // Will be hashed automatically by pre-save hook
      phoneNumber: cleanPhoneNumber,
      city: city.trim(),
      role: normalizedRole
    }

    // Only add collegeName and collegeLocation if role is student
    if (normalizedRole === 'student' && collegeName) {
      userData.collegeName = collegeName.trim()
      
      // Add college location if provided (from geocoded address or map)
      if (req.body.collegeLocation) {
        userData.collegeLocation = {}
        if (req.body.collegeLocation.coordinates) {
          userData.collegeLocation.coordinates = {
            lat: parseFloat(req.body.collegeLocation.coordinates.lat),
            lng: parseFloat(req.body.collegeLocation.coordinates.lng)
          }
        }
        if (req.body.collegeLocation.address) {
          userData.collegeLocation.address = req.body.collegeLocation.address.trim()
        }
      }
    }

    // Create user (password will be hashed automatically by pre-save hook)
    const user = await User.create(userData)

    console.log('✅ User created successfully!')

    // Verify user was actually saved
    const verifyUser = await User.findById(user._id)
    if (verifyUser) {
      console.log('Verification: User found in database!')
    } else {
      console.error('Verification: User NOT found in database!')
    }

    // Generate JWT token
    const token = generateToken(user._id)

    // Send response (password is automatically excluded by toJSON method)
    res.status(201).json({
      success: true,
      message: 'User created successfully',
      token,
      user: {
        id: user._id,
        name: user.name,
        email: user.email,
        role: user.role,
        city: user.city,
        collegeName: user.collegeName,
        collegeLocation: user.collegeLocation,
        phoneNumber: user.phoneNumber
      }
    })
  } catch (error) {
    console.error('❌ Signup error:', error)
    console.error('Error details:', {
      name: error.name,
      message: error.message,
      code: error.code,
      errors: error.errors
    })
    
    // Handle duplicate email error (MongoDB unique index)
    if (error.code === 11000) {
      return res.status(400).json({
        success: false,
        message: 'Email already exists',
        field: Object.keys(error.keyPattern)[0]
      })
    }

    // Handle validation errors (from Mongoose schema)
    if (error.name === 'ValidationError') {
      const errors = Object.values(error.errors).map(err => ({
        field: err.path,
        message: err.message
      }))
      
      return res.status(400).json({
        success: false,
        message: 'Validation error',
        errors
      })
    }

    // Generic server error
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message,
      details: process.env.NODE_ENV === 'development' ? error.stack : undefined
    })
  }
}

/**
 * Login - Authenticate user
 * 
 * Endpoint: POST /api/auth/login
 * Body: { email, password }
 */
export const login = async (req, res) => {
  try {
    const { email, password } = req.body

    // Validation
    if (!email || !password) {
      return res.status(400).json({
        success: false,
        message: 'Please provide email and password'
      })
    }

    // Find user by email
    // .select('+password') - Include password field (normally excluded)
    const user = await User.findOne({ email }).select('+password')
    
    if (!user) {
      return res.status(401).json({
        success: false,
        message: 'Invalid email or password'
      })
    }

    // Check password
    const isPasswordValid = await user.comparePassword(password)
    
    if (!isPasswordValid) {
      return res.status(401).json({
        success: false,
        message: 'Invalid email or password'
      })
    }

    // Generate JWT token
    const token = generateToken(user._id)

    // Send response
    res.json({
      success: true,
      message: 'Login successful',
      token,
      user: {
        id: user._id,
        name: user.name,
        email: user.email,
        role: user.role,
        city: user.city,
        collegeName: user.collegeName,
        collegeLocation: user.collegeLocation,
        phoneNumber: user.phoneNumber
      }
    })
  } catch (error) {
    console.error('Login error:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Get Current User
 * 
 * Endpoint: GET /api/auth/me
 * Requires: Authentication token in header
 */
export const getMe = async (req, res) => {
  try {
    // User is attached to req by auth middleware
    const user = await User.findById(req.userId)
    
    if (!user) {
      return res.status(404).json({
        success: false,
        message: 'User not found'
      })
    }

    res.json({
      success: true,
      user: {
        id: user._id,
        name: user.name,
        email: user.email,
        role: user.role,
        city: user.city,
        collegeName: user.collegeName,
        collegeLocation: user.collegeLocation,
        phoneNumber: user.phoneNumber
      }
    })
  } catch (error) {
    console.error('Get me error:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

