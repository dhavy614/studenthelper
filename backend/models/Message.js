/**
 * Message Model
 * 
 * Stores chat messages between users
 */

import mongoose from 'mongoose'

const messageSchema = new mongoose.Schema({
  // Conversation participants
  sender: {
    type: mongoose.Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  receiver: {
    type: mongoose.Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  
  // Message content
  content: {
    type: String,
    required: [true, 'Message content is required'],
    trim: true
  },
  
  // Related to property/item (optional)
  relatedTo: {
    type: {
      type: String,
      enum: ['pg', 'hostel', 'item'],
      default: null
    },
    id: {
      type: mongoose.Schema.Types.ObjectId,
      refPath: 'relatedTo.type'
    }
  },
  
  // Read status
  read: {
    type: Boolean,
    default: false
  },
  readAt: {
    type: Date,
    default: null
  }
}, {
  timestamps: true
})

// Indexes for faster queries
messageSchema.index({ sender: 1, receiver: 1, createdAt: -1 })
messageSchema.index({ receiver: 1, read: 1 })
messageSchema.index({ 'relatedTo.id': 1, 'relatedTo.type': 1 })

const Message = mongoose.model('Message', messageSchema)

export default Message

