import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useForm } from 'react-hook-form'
import toast from 'react-hot-toast'
import { API_BASE_URL } from '../../utils/constants'
import MapComponent from '../../components/Common/MapComponent'

const AddPG = () => {
  const { user } = useAuth()
  const navigate = useNavigate()
  const { register, handleSubmit, formState: { errors } } = useForm()
  const [loading, setLoading] = useState(false)
  const [coordinates, setCoordinates] = useState(null)
  const [images, setImages] = useState([])
  const [videos, setVideos] = useState([])

  const handleMapClick = (e) => {
    try {
      if (e && e.latlng) {
        const { lat, lng } = e.latlng
        console.log('📍 Map clicked at:', { lat, lng })
        setCoordinates({ lat, lng })
      }
    } catch (error) {
      console.error('Error handling map click:', error)
      toast.error('Error selecting location. Please try again.')
    }
  }

  const handleImageUpload = (e) => {
    const files = Array.from(e.target.files)
    setImages(files)
  }

  const handleVideoUpload = (e) => {
    const files = Array.from(e.target.files)
    setVideos(files)
  }

  const onSubmit = async (data) => {
    if (!coordinates) {
      toast.error('Please select location on map')
      return
    }

    setLoading(true)
    try {
      // Get auth token
      const token = localStorage.getItem('token')
      if (!token) {
        toast.error('Please login again')
        navigate('/login')
        return
      }
      
      // Trim token to remove any whitespace
      const trimmedToken = token.trim()
      console.log('🔑 Using token:', trimmedToken.substring(0, 20) + '...')

      // Create FormData for multipart/form-data
      const formData = new FormData()
      
      // Basic information
      formData.append('title', data.title)
      formData.append('location', data.location)
      formData.append('city', data.city || user.city)
      formData.append('collegeName', data.collegeName || '')
      formData.append('sharingType', data.sharingType || 'single')
      formData.append('bedrooms', data.bedrooms || '1')
      formData.append('bathrooms', data.bathrooms || '1')
      formData.append('floorNumber', data.floorNumber || '0')
      
      // Pricing
      formData.append('price', data.price)
      formData.append('securityDeposit', data.securityDeposit || '0')
      formData.append('maintenance', data.maintenance || '0')
      
      // Coordinates
      formData.append('coordinates[lat]', coordinates.lat.toString())
      formData.append('coordinates[lng]', coordinates.lng.toString())
      
      // Additional info
      if (data.preferredTenant) formData.append('preferredTenant', data.preferredTenant)
      if (data.instructions) formData.append('instructions', data.instructions)
      if (data.nearbyLandmarks) formData.append('nearbyLandmarks', data.nearbyLandmarks)
      if (data.availabilityDate) formData.append('availabilityDate', data.availabilityDate)
      
      // Facilities
      formData.append('ac', data.ac ? 'true' : 'false')
      formData.append('furnished', data.furnished ? 'true' : 'false')
      formData.append('ownerOnFirstFloor', data.ownerOnFirstFloor ? 'true' : 'false')
      formData.append('foodAvailable', data.foodAvailable ? 'true' : 'false')
      formData.append('powerBackup', data.powerBackup ? 'true' : 'false')
      formData.append('parking', data.parking ? 'true' : 'false')
      if (data.waterSupply) formData.append('waterSupply', data.waterSupply)
      
      // Add images
      images.forEach((image) => {
        formData.append('images', image)
      })
      
      // Add videos
      videos.forEach((video) => {
        formData.append('videos', video)
      })
      
      console.log('📤 Uploading PG data...', {
        title: data.title,
        city: data.city || user.city,
        imagesCount: images.length,
        videosCount: videos.length
      })
      
      const response = await fetch(`${API_BASE_URL}/pg`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${trimmedToken}`
          // Don't set Content-Type - let browser set it with boundary for FormData
        },
        body: formData
      })
      
      console.log('📡 Response status:', response.status, response.statusText)

      if (!response.ok) {
        let errorMessage = 'Failed to create PG'
        try {
          const errorData = await response.json()
          errorMessage = errorData.message || errorData.error || errorMessage
        } catch (e) {
          // If response is not JSON, use status text
          errorMessage = response.statusText || `HTTP ${response.status}`
        }
        throw new Error(errorMessage)
      }

      const result = await response.json()
      console.log('📦 API Response:', result)

      if (result.success) {
        toast.success('PG created successfully!')
        navigate('/broker/my-pgs', { state: { showSuccess: true } })
      } else {
        throw new Error(result.message || 'Failed to create PG')
      }
    } catch (error) {
      console.error('Error creating PG:', error)
      toast.error(error.message || 'Failed to add PG')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
        <h1 className="text-3xl font-bold text-gray-900 mb-8">Add New PG</h1>

        <form onSubmit={handleSubmit(onSubmit)} className="bg-white rounded-lg shadow-md p-6 space-y-6">
          {/* Basic Information */}
          <div>
            <h2 className="text-xl font-semibold mb-4">Basic Information</h2>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Title *
                </label>
                <input
                  {...register('title', { required: 'Title is required' })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="e.g., Comfortable PG near College"
                />
                {errors.title && (
                  <p className="mt-1 text-sm text-red-600">{errors.title.message}</p>
                )}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Location/Address *
                </label>
                <input
                  {...register('location', { required: 'Location is required' })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="Enter complete address"
                />
                {errors.location && (
                  <p className="mt-1 text-sm text-red-600">{errors.location.message}</p>
                )}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  City *
                </label>
                <input
                  {...register('city', { required: 'City is required' })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="Enter city"
                  defaultValue={user?.city || ''}
                />
                {errors.city && (
                  <p className="mt-1 text-sm text-red-600">{errors.city.message}</p>
                )}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  College Name *
                </label>
                <input
                  {...register('collegeName', { required: 'College name is required' })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="e.g., DDU University"
                />
                {errors.collegeName && (
                  <p className="mt-1 text-sm text-red-600">{errors.collegeName.message}</p>
                )}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Sharing Type *
                </label>
                <select
                  {...register('sharingType', { required: 'Sharing type is required' })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                >
                  <option value="single">Single</option>
                  <option value="double">Double</option>
                  <option value="triple">Triple</option>
                  <option value="quad">Quad</option>
                </select>
                {errors.sharingType && (
                  <p className="mt-1 text-sm text-red-600">{errors.sharingType.message}</p>
                )}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Bedrooms *
                </label>
                <input
                  type="number"
                  {...register('bedrooms', { required: 'Bedrooms is required', min: 1 })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="1"
                />
                {errors.bedrooms && (
                  <p className="mt-1 text-sm text-red-600">{errors.bedrooms.message}</p>
                )}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Bathrooms *
                </label>
                <input
                  type="number"
                  {...register('bathrooms', { required: 'Bathrooms is required', min: 1 })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="1"
                />
                {errors.bathrooms && (
                  <p className="mt-1 text-sm text-red-600">{errors.bathrooms.message}</p>
                )}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Floor Number
                </label>
                <input
                  type="number"
                  {...register('floorNumber', { min: 0 })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="e.g., 2 (0 for ground floor)"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Preferred Tenant Type
                </label>
                <select
                  {...register('preferredTenant')}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                >
                  <option value="">Any</option>
                  <option value="student">Student Only</option>
                  <option value="working">Working Professional Only</option>
                  <option value="both">Both</option>
                </select>
              </div>
            </div>
          </div>

          {/* Pricing Information */}
          <div>
            <h2 className="text-xl font-semibold mb-4">Pricing Information</h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Monthly Rent (₹) *
                </label>
                <input
                  type="number"
                  {...register('price', { required: 'Price is required', min: 1 })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="5000"
                />
                {errors.price && (
                  <p className="mt-1 text-sm text-red-600">{errors.price.message}</p>
                )}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Security Deposit (₹)
                </label>
                <input
                  type="number"
                  {...register('securityDeposit', { min: 0 })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="Optional"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Maintenance (₹/month)
                </label>
                <input
                  type="number"
                  {...register('maintenance', { min: 0 })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="Optional"
                />
              </div>
            </div>
          </div>

          {/* Facilities & Amenities */}
          <div>
            <h2 className="text-xl font-semibold mb-4">Facilities & Amenities</h2>
            <div className="grid grid-cols-2 md:grid-cols-3 gap-3">
              <label className="flex items-center">
                <input
                  type="checkbox"
                  {...register('ac')}
                  className="mr-2"
                />
                <span>AC Available</span>
              </label>
              <label className="flex items-center">
                <input
                  type="checkbox"
                  {...register('furnished')}
                  className="mr-2"
                />
                <span>Furnished</span>
              </label>
              <label className="flex items-center">
                <input
                  type="checkbox"
                  {...register('ownerOnFirstFloor')}
                  className="mr-2"
                />
                <span>Owner on First Floor</span>
              </label>
              <label className="flex items-center">
                <input
                  type="checkbox"
                  {...register('foodAvailable')}
                  className="mr-2"
                />
                <span>Food Available</span>
              </label>
              <label className="flex items-center">
                <input
                  type="checkbox"
                  {...register('powerBackup')}
                  className="mr-2"
                />
                <span>Power Backup</span>
              </label>
              <label className="flex items-center">
                <input
                  type="checkbox"
                  {...register('parking')}
                  className="mr-2"
                />
                <span>Parking</span>
              </label>
            </div>
            <div className="mt-4">
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Water Supply
              </label>
              <select
                {...register('waterSupply')}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
              >
                <option value="">Select</option>
                <option value="24x7">24x7</option>
                <option value="timing">Timing Based</option>
                <option value="limited">Limited</option>
              </select>
            </div>
          </div>

          {/* Additional Information */}
          <div>
            <h2 className="text-xl font-semibold mb-4">Additional Information</h2>
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Instructions / Rules
                </label>
                <textarea
                  {...register('instructions')}
                  rows="4"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="Any special instructions or rules for tenants..."
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Nearby Landmarks
                </label>
                <input
                  {...register('nearbyLandmarks')}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="e.g., Near College Gate 2, 500m from Bus Stop"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Availability Date
                </label>
                <input
                  type="date"
                  {...register('availabilityDate')}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                />
              </div>
            </div>
          </div>

          {/* Map Location */}
          <div>
            <h2 className="text-xl font-semibold mb-4">Select Location on Map *</h2>
            <div className="h-96 rounded-lg overflow-hidden border border-gray-300">
              <MapComponent
                center={[22.6944, 72.8606]}
                markers={coordinates ? [{ lat: coordinates.lat, lng: coordinates.lng }] : []}
                onMapClick={handleMapClick}
              />
            </div>
            <p className="mt-2 text-sm text-gray-600">
              Click on the map to set your PG location
            </p>
            {coordinates && (
              <p className="mt-1 text-sm text-primary-600">
                Location selected: {coordinates.lat.toFixed(4)}, {coordinates.lng.toFixed(4)}
              </p>
            )}
          </div>

          {/* Images */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Upload Photos
            </label>
            <input
              type="file"
              multiple
              accept="image/*"
              onChange={handleImageUpload}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
            />
            {images.length > 0 && (
              <p className="mt-2 text-sm text-gray-600">{images.length} image(s) selected</p>
            )}
          </div>

          {/* Videos */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Upload Videos
            </label>
            <input
              type="file"
              multiple
              accept="video/*"
              onChange={handleVideoUpload}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
            />
            {videos.length > 0 && (
              <p className="mt-2 text-sm text-gray-600">{videos.length} video(s) selected</p>
            )}
          </div>

          {/* Submit */}
          <div className="flex space-x-4">
            <button
              type="submit"
              disabled={loading}
              className="flex-1 bg-primary-600 text-white px-6 py-3 rounded-lg hover:bg-primary-700 transition disabled:opacity-50"
            >
              {loading ? 'Adding PG...' : 'Add PG'}
            </button>
            <button
              type="button"
              onClick={() => navigate('/broker/dashboard')}
              className="px-6 py-3 border border-gray-300 rounded-lg hover:bg-gray-50 transition"
            >
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default AddPG
