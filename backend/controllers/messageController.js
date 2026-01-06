/**
 * Message Controller
 * 
 * Handles chat/messaging operations
 */

import Message from '../models/Message.js'
import User from '../models/User.js'
import mongoose from 'mongoose'

/**
 * Get conversations for authenticated user
 * Returns list of users the current user has conversations with
 */
export const getConversations = async (req, res) => {
  try {
    const userId = req.userId

    // Get all messages where user is sender or receiver
    const messages = await Message.find({
      $or: [{ sender: userId }, { receiver: userId }]
    })
      .populate('sender', 'name email')
      .populate('receiver', 'name email')
      .sort({ createdAt: -1 })

    // Group by conversation partner
    const conversationsMap = new Map()

    messages.forEach(msg => {
      const partnerId = msg.sender._id.toString() === userId 
        ? msg.receiver._id.toString() 
        : msg.sender._id.toString()
      
      const partner = msg.sender._id.toString() === userId 
        ? msg.receiver 
        : msg.sender

      if (!conversationsMap.has(partnerId)) {
        conversationsMap.set(partnerId, {
          user: {
            id: partner._id,
            name: partner.name,
            email: partner.email
          },
          lastMessage: msg.content,
          lastMessageTime: msg.createdAt,
          unreadCount: 0,
          relatedTo: msg.relatedTo || null
        })
      }

      // Count unread messages
      if (msg.receiver._id.toString() === userId && !msg.read) {
        const conv = conversationsMap.get(partnerId)
        conv.unreadCount++
      }
    })

    const conversations = Array.from(conversationsMap.values())
      .sort((a, b) => new Date(b.lastMessageTime) - new Date(a.lastMessageTime))

    res.json({
      success: true,
      count: conversations.length,
      conversations
    })
  } catch (error) {
    console.error('Error fetching conversations:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Get messages between authenticated user and another user
 */
export const getMessages = async (req, res) => {
  try {
    const { userId: otherUserId } = req.params
    const currentUserId = req.userId

    if (!mongoose.Types.ObjectId.isValid(otherUserId)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid user ID format'
      })
    }

    // Get all messages between these two users
    const messages = await Message.find({
      $or: [
        { sender: currentUserId, receiver: otherUserId },
        { sender: otherUserId, receiver: currentUserId }
      ]
    })
      .populate('sender', 'name email')
      .populate('receiver', 'name email')
      .sort({ createdAt: 1 }) // Oldest first

    // Mark messages as read
    await Message.updateMany(
      {
        sender: otherUserId,
        receiver: currentUserId,
        read: false
      },
      {
        read: true,
        readAt: new Date()
      }
    )

    res.json({
      success: true,
      count: messages.length,
      messages
    })
  } catch (error) {
    console.error('Error fetching messages:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Send a message
 */
export const sendMessage = async (req, res) => {
  try {
    const { receiverId, content, relatedTo } = req.body
    const senderId = req.userId

    if (!receiverId || !content) {
      return res.status(400).json({
        success: false,
        message: 'Receiver ID and message content are required'
      })
    }

    if (!mongoose.Types.ObjectId.isValid(receiverId)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid receiver ID format'
      })
    }

    // Check if receiver exists
    const receiver = await User.findById(receiverId)
    if (!receiver) {
      return res.status(404).json({
        success: false,
        message: 'Receiver not found'
      })
    }

    // Don't allow sending message to self
    if (receiverId === senderId) {
      return res.status(400).json({
        success: false,
        message: 'Cannot send message to yourself'
      })
    }

    const messageData = {
      sender: senderId,
      receiver: receiverId,
      content: content.trim(),
      read: false
    }

    // Add relatedTo if provided
    if (relatedTo && relatedTo.type && relatedTo.id) {
      messageData.relatedTo = {
        type: relatedTo.type,
        id: relatedTo.id
      }
    }

    const message = await Message.create(messageData)
    await message.populate('sender', 'name email')
    await message.populate('receiver', 'name email')

    res.status(201).json({
      success: true,
      message: 'Message sent successfully',
      data: message
    })
  } catch (error) {
    console.error('Error sending message:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Mark messages as read
 */
export const markAsRead = async (req, res) => {
  try {
    const { messageId } = req.params
    const userId = req.userId

    if (!mongoose.Types.ObjectId.isValid(messageId)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid message ID format'
      })
    }

    const message = await Message.findById(messageId)
    if (!message) {
      return res.status(404).json({
        success: false,
        message: 'Message not found'
      })
    }

    // Only receiver can mark as read
    if (message.receiver.toString() !== userId) {
      return res.status(403).json({
        success: false,
        message: 'Not authorized to mark this message as read'
      })
    }

    message.read = true
    message.readAt = new Date()
    await message.save()

    res.json({
      success: true,
      message: 'Message marked as read',
      data: message
    })
  } catch (error) {
    console.error('Error marking message as read:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

/**
 * Get unread message count for authenticated user
 */
export const getUnreadCount = async (req, res) => {
  try {
    const userId = req.userId

    const count = await Message.countDocuments({
      receiver: userId,
      read: false
    })

    res.json({
      success: true,
      unreadCount: count
    })
  } catch (error) {
    console.error('Error fetching unread count:', error)
    res.status(500).json({
      success: false,
      message: 'Server error',
      error: error.message
    })
  }
}

