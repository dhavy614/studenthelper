/**
 * Test script to verify distance route is working
 * Run: node test-distance-route.js
 * 
 * Note: Uses native fetch (available in Node.js 18+)
 */

const API_BASE_URL = 'http://localhost:5000/api'

async function testDistanceRoute() {
  console.log('🧪 Testing Distance Route...\n')

  // Test 1: Check if route exists
  console.log('1️⃣ Testing POST /api/distance/calculate')
  try {
    const response = await fetch(`${API_BASE_URL}/distance/calculate`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer test-token'
      },
      body: JSON.stringify({
        originCoordinates: { lat: 22.6944, lng: 72.8606 },
        destinationCoordinates: { lat: 22.7000, lng: 72.8700 }
      })
    })

    const text = await response.text()
    console.log(`   Status: ${response.status}`)
    console.log(`   Response: ${text.substring(0, 200)}`)
    
    if (response.status === 401) {
      console.log('   ✅ Route exists! (401 is expected without valid token)')
    } else if (response.status === 404) {
      console.log('   ❌ Route NOT FOUND - Server needs restart!')
    } else {
      console.log(`   ✅ Route exists! Status: ${response.status}`)
    }
  } catch (error) {
    console.error('   ❌ Error:', error.message)
    console.log('   💡 Make sure backend server is running on port 5000')
  }

  console.log('\n2️⃣ Testing POST /api/distance/validate-location')
  try {
    const response = await fetch(`${API_BASE_URL}/distance/validate-location`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        lat: 22.6944,
        lng: 72.8606
      })
    })

    const result = await response.json()
    console.log(`   Status: ${response.status}`)
    console.log(`   Response:`, result)
    
    if (response.status === 200) {
      console.log('   ✅ Route works!')
    } else {
      console.log(`   ⚠️  Route exists but returned status: ${response.status}`)
    }
  } catch (error) {
    console.error('   ❌ Error:', error.message)
  }

  console.log('\n✅ Test completed!')
}

testDistanceRoute()

