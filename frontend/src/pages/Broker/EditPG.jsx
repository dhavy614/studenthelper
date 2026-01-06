import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useForm } from 'react-hook-form'
import MapComponent from '../../components/Common/MapComponent'
import toast from 'react-hot-toast'
import { API_BASE_URL } from '../../utils/constants'

const EditPG = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const { user } = useAuth()
  const { register, handleSubmit, formState: { errors }, setValue } = useForm()
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [images, setImages] = useState([])
  const [videos, setVideos] = useState([])
  const [coordinates, setCoordinates] = useState(null)

  useEffect(() => {
    if (id) {
      fetchPG()
    }
  }, [id])

  const fetchPG = async () => {
    try {
      setLoading(true)
      const token = localStorage.getItem('token')
      
      if (!token) {
        toast.error('Please login again')
        navigate('/login')
        return
      }

      const response = await fetch(`${API_BASE_URL}/pg/${id}`, {
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      })

      if (!response.ok) {
        throw new Error(`Failed to fetch PG: ${response.status}`)
      }

      const pg = await response.json()

      // Spring Boot returns PG object directly
      if (pg && pg.id) {
        // Set form values - map Spring Boot fields to frontend fields
        setValue('title', pg.name || '')
        setValue('location', pg.address || '')
        setValue('city', pg.city || '')
        setValue('price', pg.rent || 0)
        setValue('securityDeposit', pg.depositAmount || 0)
        setValue('instructions', pg.description || '')
        setValue('ac', pg.hasAc || false)
        setValue('furnished', pg.isFurnished || false)
        setValue('ownerOnFirstFloor', pg.ownerOnFirstFloor || false)
        setValue('foodAvailable', pg.hasMess || false)
        setValue('parking', pg.hasParking || false)
        
        // Set coordinates
        if (pg.latitude && pg.longitude) {
          setCoordinates({
            lat: pg.latitude,
            lng: pg.longitude
          })
        }
      } else {
        toast.error('Failed to fetch PG details')
        navigate('/broker/my-pgs')
      }
    } catch (error) {
      console.error('Error fetching PG:', error)
      toast.error('Failed to fetch PG: ' + (error.message || 'Unknown error'))
      navigate('/broker/my-pgs')
    } finally {
      setLoading(false)
    }
  }

  const handleImageUpload = (e) => {
    const files = Array.from(e.target.files)
    setImages(prev => [...prev, ...files])
  }

  const handleVideoUpload = (e) => {
    const files = Array.from(e.target.files)
    setVideos(prev => [...prev, ...files])
  }

  const handleMapClick = (e) => {
    const { lat, lng } = e.latlng
    setCoordinates({ lat, lng })
    setValue('latitude', lat)
    setValue('longitude', lng)
  }

  const onSubmit = async (data) => {
    if (!coordinates) {
      toast.error('Please select location on map')
      return
    }

    setSubmitting(true)
    try {
      const token = localStorage.getItem('token')
      if (!token) {
        toast.error('Please login again')
        navigate('/login')
        return
      }

      // Create JSON payload matching Spring Boot PGRequest DTO
      const requestBody = {
        name: data.title,
        city: data.city || user.city,
        address: data.location,
        latitude: coordinates.lat,
        longitude: coordinates.lng,
        rent: parseFloat(data.price),
        depositAmount: parseFloat(data.securityDeposit) || 0,
        description: data.instructions || '',
        isFurnished: data.furnished || false,
        hasAc: data.ac || false,
        hasWifi: true,
        hasParking: data.parking || false,
        hasMess: data.foodAvailable || false,
        ownerOnFirstFloor: data.ownerOnFirstFloor || false,
        imageUrls: []
      }
      
      console.log('📤 Updating PG...', requestBody)
      
      const response = await fetch(`${API_BASE_URL}/pg/${id}`, {
        method: 'PUT',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(requestBody)
      })

      if (!response.ok) {
        const errorText = await response.text()
        console.error('Error response:', errorText)
        throw new Error(`Failed to update PG: ${response.status}`)
      }

      const result = await response.json()
      console.log('📦 API Response:', result)

      // Spring Boot returns PG object directly
      if (result && result.id) {
        toast.success('PG updated successfully!')
        navigate('/broker/my-pgs')
      } else {
        throw new Error('Invalid response from server')
      }
    } catch (error) {
      console.error('Error updating PG:', error)
      toast.error(error.message || 'Failed to update PG')
    } finally {
      setSubmitting(false)
    }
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
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
        <h1 className="text-3xl font-bold text-gray-900 mb-8">Edit PG</h1>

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
                  College Name *
                </label>
                <input
                  {...register('collegeName', { required: 'College name is required' })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="Enter nearby college name"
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
                  <option value="">Select</option>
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
                  placeholder="2"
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
                  <option value="both">Both</option>
                  <option value="student">Student Only</option>
                  <option value="working">Working Professional Only</option>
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
                <span className="text-sm">AC Available</span>
              </label>
              <label className="flex items-center">
                <input
                  type="checkbox"
                  {...register('furnished')}
                  className="mr-2"
                />
                <span className="text-sm">Furnished</span>
              </label>
              <label className="flex items-center">
                <input
                  type="checkbox"
                  {...register('ownerOnFirstFloor')}
                  className="mr-2"
                />
                <span className="text-sm">Owner on First Floor</span>
              </label>
              <label className="flex items-center">
                <input
                  type="checkbox"
                  {...register('foodAvailable')}
                  className="mr-2"
                />
                <span className="text-sm">Food Available</span>
              </label>
              <label className="flex items-center">
                <input
                  type="checkbox"
                  {...register('powerBackup')}
                  className="mr-2"
                />
                <span className="text-sm">Power Backup</span>
              </label>
              <label className="flex items-center">
                <input
                  type="checkbox"
                  {...register('parking')}
                  className="mr-2"
                />
                <span className="text-sm">Parking Available</span>
              </label>
            </div>
            <div className="mt-4 grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Water Supply
                </label>
                <select
                  {...register('waterSupply')}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                >
                  <option value="24x7">24x7 Available</option>
                  <option value="timing">Timing Based</option>
                  <option value="limited">Limited</option>
                </select>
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

          {/* Nearby Landmarks */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Nearby Landmarks (comma separated)
            </label>
            <input
              {...register('nearbyLandmarks')}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
              placeholder="e.g., Metro Station, Shopping Mall, Hospital"
            />
            <p className="mt-1 text-xs text-gray-500">Help students find your PG easily</p>
          </div>

          {/* Instructions/Rules */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Instructions / Rules *
            </label>
            <textarea
              {...register('instructions', { required: 'Instructions/Rules are required' })}
              rows="4"
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
              placeholder="Enter special instructions, rules, or any important information (e.g., No smoking, No loud music after 10 PM, etc.)"
            />
            {errors.instructions && (
              <p className="mt-1 text-sm text-red-600">{errors.instructions.message}</p>
            )}
          </div>

          <div>
            <h2 className="text-xl font-semibold mb-4">Update Location on Map *</h2>
            <div className="h-96 rounded-lg overflow-hidden border border-gray-300">
              <MapComponent
                center={coordinates ? [coordinates.lat, coordinates.lng] : [22.6944, 72.8606]}
                markers={coordinates ? [{ lat: coordinates.lat, lng: coordinates.lng }] : []}
                onMapClick={handleMapClick}
              />
            </div>
            <p className="mt-2 text-sm text-gray-600">
              Click on the map to update your PG location
            </p>
            {coordinates && (
              <p className="mt-1 text-sm text-primary-600">
                Location: {coordinates.lat.toFixed(4)}, {coordinates.lng.toFixed(4)}
              </p>
            )}
            <input type="hidden" {...register('latitude')} />
            <input type="hidden" {...register('longitude')} />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Upload Additional Photos (Optional)
            </label>
            <input
              type="file"
              multiple
              accept="image/*"
              onChange={handleImageUpload}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
            />
            {images.length > 0 && (
              <p className="mt-2 text-sm text-gray-600">{images.length} new image(s) selected</p>
            )}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Upload Additional Videos (Optional)
            </label>
            <input
              type="file"
              multiple
              accept="video/*"
              onChange={handleVideoUpload}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
            />
            {videos.length > 0 && (
              <p className="mt-2 text-sm text-gray-600">{videos.length} new video(s) selected</p>
            )}
          </div>

          <div className="flex space-x-4">
            <button
              type="submit"
              disabled={submitting}
              className="flex-1 bg-primary-600 text-white px-6 py-3 rounded-lg hover:bg-primary-700 transition disabled:opacity-50"
            >
              {submitting ? 'Updating PG...' : 'Update PG'}
            </button>
            <button
              type="button"
              onClick={() => navigate('/broker/my-pgs')}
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

export default EditPG
