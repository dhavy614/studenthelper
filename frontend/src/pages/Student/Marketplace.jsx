import { useState, useEffect } from 'react'
import { useAuth } from '../../context/AuthContext'
import { FaSearch, FaRupeeSign, FaUser, FaComments, FaPlus, FaList } from 'react-icons/fa'
import { motion } from 'framer-motion'
import { useNavigate, Link } from 'react-router-dom'
import { API_BASE_URL } from '../../utils/constants'
import toast from 'react-hot-toast'


const Marketplace = () => {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [items, setItems] = useState([])
  const [filteredItems, setFilteredItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [searchTerm, setSearchTerm] = useState('')
  const [category, setCategory] = useState('')

  const categories = ['books', 'electronics', 'furniture', 'clothing', 'other']

  useEffect(() => {
    const fetchItems = async () => {
      try {
        setLoading(true)
        const params = new URLSearchParams({
          city: user?.city || '',
          status: 'available'
        })
        
        const response = await fetch(`${API_BASE_URL}/item?${params.toString()}`)
        const result = await response.json()
        
        if (result.success) {
          const mappedItems = (result.items || []).map(item => ({
            id: item._id || item.id,
            title: item.title,
            description: item.description,
            price: item.price,
            category: item.category,
            condition: item.condition,
            images: item.images || [],
            seller: item.seller ? {
              id: item.seller._id || item.seller.id,
              name: item.seller.name
            } : { id: '', name: 'Unknown' },
            city: item.city,
            negotiable: item.negotiable
          }))
          setItems(mappedItems)
          setFilteredItems(mappedItems)
        } else {
          toast.error(result.message || 'Failed to fetch items')
          setItems([])
          setFilteredItems([])
        }
      } catch (error) {
        console.error('Error fetching items:', error)
        toast.error('Failed to fetch items')
        setItems([])
        setFilteredItems([])
      } finally {
        setLoading(false)
      }
    }
    
    if (user?.city) {
      fetchItems()
    } else {
      setLoading(false)
    }
  }, [user?.city])

  useEffect(() => {
    let filtered = [...items]

    if (searchTerm) {
      filtered = filtered.filter(item =>
        item.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
        item.description.toLowerCase().includes(searchTerm.toLowerCase())
      )
    }

    if (category) {
      filtered = filtered.filter(item => item.category.toLowerCase() === category.toLowerCase())
    }

    setFilteredItems(filtered)
  }, [items, searchTerm, category])

  const handleContact = (item) => {
    if (!user) {
      toast.error('Please login to contact seller')
      navigate('/login')
      return
    }
    
    const sellerId = item.seller?._id || item.seller?.id || item.sellerId
    const itemId = item._id || item.id
    
    if (!sellerId) {
      toast.error('Seller information not available')
      return
    }
    
    console.log('💬 Contacting seller:', { sellerId, itemId })
    navigate(`/chat?user=${sellerId}&property=${itemId}&type=item`)
  }

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="mb-6">
          <div className="flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
            <div>
              <h1 className="text-3xl font-bold text-gray-900 mb-2">Marketplace</h1>
              <p className="text-gray-600">Buy and sell items with fellow students</p>
            </div>
            <div className="flex flex-col sm:flex-row gap-2 w-full sm:w-auto">
              <Link
                to="/student/my-items"
                className="bg-gray-600 text-white px-4 py-2 rounded-lg hover:bg-gray-700 transition flex items-center justify-center space-x-2"
              >
                <FaList />
                <span>My Items</span>
              </Link>
              <Link
                to="/student/add-item"
                className="bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700 transition flex items-center justify-center space-x-2"
              >
                <FaPlus />
                <span>Add Item</span>
              </Link>
            </div>
          </div>
        </div>

        <div className="bg-white rounded-lg shadow-md p-4 mb-6">
          <div className="flex flex-col md:flex-row gap-4">
            <div className="flex-1 relative">
              <FaSearch className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" />
              <input
                type="text"
                placeholder="Search items..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
              />
            </div>
            <select
              value={category}
              onChange={(e) => setCategory(e.target.value)}
              className="px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
            >
              <option value="">All Categories</option>
              {categories.map(cat => (
                <option key={cat} value={cat}>{cat}</option>
              ))}
            </select>
          </div>
        </div>

        <div className="mb-4">
          <p className="text-gray-600">
            {filteredItems.length} {filteredItems.length === 1 ? 'item found' : 'items found'}
          </p>
        </div>

        {filteredItems.length > 0 ? (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {filteredItems.map((item) => (
              <motion.div
                key={item.id}
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                className="bg-white rounded-lg shadow-md overflow-hidden hover:shadow-lg transition"
              >
                <div className="h-48 bg-gray-200">
                  {item.images && item.images.length > 0 ? (
                    <img
                      src={item.images[0]}
                      alt={item.title}
                      className="w-full h-full object-cover"
                    />
                  ) : (
                    <div className="w-full h-full flex items-center justify-center text-gray-400">
                      No Image
                    </div>
                  )}
                </div>
                <div className="p-4">
                  <div className="mb-2">
                    <span className="bg-primary-100 text-primary-800 text-xs px-2 py-1 rounded capitalize">
                      {item.category}
                    </span>
                    {item.condition && (
                      <span className="ml-2 bg-gray-100 text-gray-800 text-xs px-2 py-1 rounded capitalize">
                        {item.condition}
                      </span>
                    )}
                  </div>
                  <h3 className="text-xl font-semibold mb-2">{item.title}</h3>
                  <p className="text-gray-600 text-sm mb-3 line-clamp-2">{item.description}</p>
                  <div className="flex items-center justify-between mb-3">
                    <div className="flex items-center text-primary-600 font-bold text-xl">
                      <FaRupeeSign />
                      <span>{item.price}</span>
                    </div>
                    <div className="flex items-center text-gray-600 text-sm">
                      <FaUser className="mr-1" />
                      <span>{item.seller.name}</span>
                    </div>
                  </div>
                  <button
                    onClick={() => handleContact(item)}
                    className="w-full bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700 transition flex items-center justify-center space-x-2 disabled:opacity-50 disabled:cursor-not-allowed"
                    disabled={!item.seller?._id && !item.seller?.id}
                  >
                    <FaComments />
                    <span>Contact Seller</span>
                  </button>
                </div>
              </motion.div>
            ))}
          </div>
        ) : (
          <div className="bg-white rounded-lg shadow-md p-12 text-center">
            <p className="text-gray-600 text-lg mb-4">No items found</p>
            <Link
              to="/student/add-item"
              className="inline-block bg-primary-600 text-white px-6 py-2 rounded-lg hover:bg-primary-700 transition flex items-center space-x-2 mx-auto"
            >
              <FaPlus />
              <span>Post Your First Item</span>
            </Link>
          </div>
        )}
      </div>
    </div>
  )
}

export default Marketplace

