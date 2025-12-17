
# Tour Place API Documentation

A RESTful API for managing tourist places, user authentication, favorites, and file uploads.

## Base URL

```
http://localhost:8080/api
```

## Authentication

The API uses **Bearer Token** authentication for protected endpoints. After successful login or registration, you will receive a JWT token that should be included in the `Authorization` header:

```
Authorization: Bearer <your-token-here>
```

### Getting a Token

1. **Register** → Receive OTP via email
2. **Verify OTP** → Get access token
3. **Login** → Get access token

---

## API Endpoints

### 🔐 Authentication Endpoints (`/api/v1/auth`)

#### 1. Register User
**Endpoint:** `POST /api/v1/auth/register`  
**Authorization:** ❌ Not Required (Public)

Register a new user. An OTP will be sent to the provided email address.

**Request Body:**
```json
{
  "fullName": "John Doe",
  "email": "john.doe@example.com",
  "password": "SecurePassword123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "OTP sent to email. Please verify OTP to complete registration.",
  "status": "OK",
  "timestamp": "2025-11-28T10:00:00"
}
```

**Validation:**
- `fullName`: 3-150 characters
- `email`: Valid email format
- `password`: 6-100 characters

---

#### 2. Verify OTP
**Endpoint:** `POST /api/v1/auth/verify-otp`  
**Authorization:** ❌ Not Required (Public)

Verify the OTP received via email to complete registration.

**Request Body:**
```json
{
  "email": "john.doe@example.com",
  "otp": "123456"
}
```

**Response:**
```json
{
  "success": true,
  "message": "User registered and verified successfully",
  "status": "OK",
  "payload": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "user": {
      "userId": "550e8400-e29b-41d4-a716-446655440000",
      "fullName": "John Doe",
      "email": "john.doe@example.com",
      "role": "USER"
    }
  },
  "timestamp": "2025-11-28T10:00:00"
}
```

**Note:** OTP expires after **2 minutes**.

---

#### 3. Resend OTP
**Endpoint:** `POST /api/v1/auth/resend-otp`  
**Authorization:** ❌ Not Required (Public)

Resend OTP to user's email if the previous OTP expired or was not received.

**Request Body:**
```json
{
  "fullName": "John Doe",
  "email": "john.doe@example.com",
  "password": "SecurePassword123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "OTP sent to email. Please verify OTP to complete registration.",
  "status": "OK",
  "timestamp": "2025-11-28T10:00:00"
}
```

---

#### 4. Login
**Endpoint:** `POST /api/v1/auth/login`  
**Authorization:** ❌ Not Required (Public)

Login with email and password to get an access token.

**Request Body:**
```json
{
  "email": "john.doe@example.com",
  "password": "SecurePassword123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "status": "OK",
  "payload": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "user": {
      "userId": "550e8400-e29b-41d4-a716-446655440000",
      "fullName": "John Doe",
      "email": "john.doe@example.com",
      "role": "USER"
    }
  },
  "timestamp": "2025-11-28T10:00:00"
}
```

---

#### 5. Get User Profile
**Endpoint:** `GET /api/v1/auth/profile`  
**Authorization:** ✅ Required (Bearer Token)

Get the current authenticated user's profile information.

**Headers:**
```
Authorization: Bearer <your-token>
```

**Response:**
```json
{
  "success": true,
  "message": "User profile retrieved successfully",
  "status": "OK",
  "payload": {
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "fullName": "John Doe",
    "email": "john.doe@example.com",
    "role": "USER"
  },
  "timestamp": "2025-11-28T10:00:00"
}
```

---

### 📍 Place Endpoints (`/api/v1/places`)

#### 1. Create Place
**Endpoint:** `POST /api/v1/places`  
**Authorization:** ✅ Required (ROLE_ADMIN)

Create a new place. Optionally include `mainImageUrl` (get URL from `/api/v1/file/upload` endpoint).

**Headers:**
```
Authorization: Bearer <admin-token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "placeName": "Angkor Wat",
  "description": "A magnificent temple complex in Cambodia",
  "lat": 13.4125,
  "longitude": 103.8670,
  "mainImageUrl": "http://localhost:8080/api/v1/file/view?fileName=main_image/uuid.jpg"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Place created successfully",
  "status": "CREATED",
  "payload": {
    "placeId": "5e62b508-8616-400e-9fee-f744c0074f73",
    "placeName": "Angkor Wat",
    "description": "A magnificent temple complex in Cambodia",
    "mainImage": "http://localhost:8080/api/v1/file/view?fileName=main_image/uuid.jpg",
    "lat": 13.4125,
    "longitude": 103.8670,
    "additionalImages": [],
    "isFavorite": null,
    "createdAt": "2025-11-28T10:00:00",
    "updatedAt": "2025-11-28T10:00:00"
  },
  "timestamp": "2025-11-28T10:00:00"
}
```

---

#### 2. Get All Places
**Endpoint:** `GET /api/v1/places`  
**Authorization:** ❌ Not Required (Public)

Get a list of all places.

**Response:**
```json
{
  "success": true,
  "message": "Places retrieved successfully",
  "status": "OK",
  "payload": [
    {
      "placeId": "5e62b508-8616-400e-9fee-f744c0074f73",
      "placeName": "Angkor Wat",
      "description": "A magnificent temple complex",
      "mainImage": "http://localhost:8080/api/v1/file/view?fileName=main_image/uuid.jpg",
      "lat": 13.4125,
      "longitude": 103.8670,
      "additionalImages": [],
      "isFavorite": null,
      "createdAt": "2025-11-28T10:00:00",
      "updatedAt": "2025-11-28T10:00:00"
    }
  ],
  "timestamp": "2025-11-28T10:00:00"
}
```

---

#### 3. Get Place by ID
**Endpoint:** `GET /api/v1/places/{id}`  
**Authorization:** ⚠️ Optional (Public, but includes `isFavorite` if authenticated)

Get a specific place by ID. If you provide a Bearer token, the response will include `isFavorite` field.

**Without Token:**
```json
{
  "success": true,
  "message": "Place retrieved successfully",
  "status": "OK",
  "payload": {
    "placeId": "5e62b508-8616-400e-9fee-f744c0074f73",
    "placeName": "Angkor Wat",
    "description": "A magnificent temple complex",
    "mainImage": "http://localhost:8080/api/v1/file/view?fileName=main_image/uuid.jpg",
    "lat": 13.4125,
    "longitude": 103.8670,
    "additionalImages": [],
    "isFavorite": null,
    "createdAt": "2025-11-28T10:00:00",
    "updatedAt": "2025-11-28T10:00:00"
  },
  "timestamp": "2025-11-28T10:00:00"
}
```

**With Bearer Token:**
```json
{
  "success": true,
  "message": "Place retrieved successfully",
  "status": "OK",
  "payload": {
    "placeId": "5e62b508-8616-400e-9fee-f744c0074f73",
    "placeName": "Angkor Wat",
    "description": "A magnificent temple complex",
    "mainImage": "http://localhost:8080/api/v1/file/view?fileName=main_image/uuid.jpg",
    "lat": 13.4125,
    "longitude": 103.8670,
    "additionalImages": [],
    "isFavorite": true,
    "createdAt": "2025-11-28T10:00:00",
    "updatedAt": "2025-11-28T10:00:00"
  },
  "timestamp": "2025-11-28T10:00:00"
}
```

---

#### 4. Search Places
**Endpoint:** `GET /api/v1/places/search?query={searchTerm}`  
**Authorization:** ❌ Not Required (Public)

Search places by name. Returns lightweight results with only `placeId` and `placeName` (like YouTube search).

**Query Parameters:**
- `query` (required): Search term

**Example:**
```
GET /api/v1/places/search?query=Khmer
```

**Response:**
```json
{
  "success": true,
  "message": "Search results retrieved successfully",
  "status": "OK",
  "payload": [
    {
      "placeId": "5e62b508-8616-400e-9fee-f744c0074f73",
      "placeName": "Khmer Temple"
    },
    {
      "placeId": "7f73c619-9727-511f-0gff-g855d1185g84",
      "placeName": "Khmer Empire Museum"
    }
  ],
  "timestamp": "2025-11-28T10:00:00"
}
```

---

#### 5. Update Place
**Endpoint:** `PUT /api/v1/places/{id}`  
**Authorization:** ✅ Required (ROLE_ADMIN)

Update an existing place. Optionally include `mainImageUrl` (get URL from `/api/v1/file/upload` endpoint).

**Headers:**
```
Authorization: Bearer <admin-token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "placeName": "Angkor Wat Temple",
  "description": "Updated description",
  "lat": 13.4125,
  "longitude": 103.8670,
  "mainImageUrl": "http://localhost:8080/api/v1/file/view?fileName=main_image/new-uuid.jpg"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Place updated successfully",
  "status": "OK",
  "payload": {
    "placeId": "5e62b508-8616-400e-9fee-f744c0074f73",
    "placeName": "Angkor Wat Temple",
    "description": "Updated description",
    "mainImage": "http://localhost:8080/api/v1/file/view?fileName=main_image/new-uuid.jpg",
    "lat": 13.4125,
    "longitude": 103.8670,
    "additionalImages": [],
    "isFavorite": null,
    "createdAt": "2025-11-28T10:00:00",
    "updatedAt": "2025-11-28T10:05:00"
  },
  "timestamp": "2025-11-28T10:05:00"
}
```

---

#### 6. Delete Place
**Endpoint:** `DELETE /api/v1/places/{id}`  
**Authorization:** ✅ Required (ROLE_ADMIN)

Delete a place by ID.

**Headers:**
```
Authorization: Bearer <admin-token>
```

**Response:**
```json
{
  "success": true,
  "message": "Place deleted successfully",
  "status": "OK",
  "timestamp": "2025-11-28T10:00:00"
}
```

---

#### 7. Add Additional Images to Place
**Endpoint:** `POST /api/v1/places/{id}/images`  
**Authorization:** ✅ Required (ROLE_ADMIN)

Add additional images to a place by providing a list of image URLs.

**Headers:**
```
Authorization: Bearer <admin-token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "imageUrls": [
    "http://localhost:8080/api/v1/file/view?fileName=detail_image/uuid1.jpg",
    "http://localhost:8080/api/v1/file/view?fileName=detail_image/uuid2.jpg"
  ]
}
```

**Response:**
```json
{
  "success": true,
  "message": "Images added successfully",
  "status": "CREATED",
  "timestamp": "2025-11-28T10:00:00"
}
```

---

### ⭐ Favorite Endpoints (`/api/v1/favorites`)

All favorite endpoints require **ROLE_USER** (Bearer Token).

#### 1. Add Favorite
**Endpoint:** `POST /api/v1/favorites/{placeId}`  
**Authorization:** ✅ Required (ROLE_USER)

Add a place to user's favorites.

**Headers:**
```
Authorization: Bearer <user-token>
```

**Response:**
```json
{
  "success": true,
  "message": "Place added to favorites",
  "status": "CREATED",
  "payload": {
    "favId": "8a91c720-a83b-62e1-1hgg-h966e2296h95",
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "placeId": "5e62b508-8616-400e-9fee-f744c0074f73",
    "placeName": "Angkor Wat",
    "mainImage": "http://localhost:8080/api/v1/file/view?fileName=main_image/uuid.jpg",
    "createdAt": "2025-11-28T10:00:00"
  },
  "timestamp": "2025-11-28T10:00:00"
}
```

---

#### 2. Get All Favorites
**Endpoint:** `GET /api/v1/favorites`  
**Authorization:** ✅ Required (ROLE_USER)

Get all favorites for the authenticated user.

**Headers:**
```
Authorization: Bearer <user-token>
```

**Response:**
```json
{
  "success": true,
  "message": "Favorites retrieved successfully",
  "status": "OK",
  "payload": [
    {
      "favId": "8a91c720-a83b-62e1-1hgg-h966e2296h95",
      "userId": "550e8400-e29b-41d4-a716-446655440000",
      "placeId": "5e62b508-8616-400e-9fee-f744c0074f73",
      "placeName": "Angkor Wat",
      "mainImage": "http://localhost:8080/api/v1/file/view?fileName=main_image/uuid.jpg",
      "createdAt": "2025-11-28T10:00:00"
    }
  ],
  "timestamp": "2025-11-28T10:00:00"
}
```

---

#### 3. Remove Favorite
**Endpoint:** `DELETE /api/v1/favorites/{placeId}`  
**Authorization:** ✅ Required (ROLE_USER)

Remove a place from user's favorites.

**Headers:**
```
Authorization: Bearer <user-token>
```

**Response:**
```json
{
  "success": true,
  "message": "Place removed from favorites",
  "status": "OK",
  "timestamp": "2025-11-28T10:00:00"
}
```

---

#### 4. Check Favorite
**Endpoint:** `GET /api/v1/favorites/check/{placeId}`  
**Authorization:** ✅ Required (ROLE_USER)

Check if a place is in user's favorites.

**Headers:**
```
Authorization: Bearer <user-token>
```

**Response:**
```json
{
  "success": true,
  "message": "Check completed",
  "status": "OK",
  "payload": true,
  "timestamp": "2025-11-28T10:00:00"
}
```

---

### 📁 File Endpoints (`/api/v1/file`)

#### 1. Upload File
**Endpoint:** `POST /api/v1/file/upload`  
**Authorization:** ✅ Required (Bearer Token)

Upload a file to MinIO storage. Returns a file URL that can be used in place creation/update.

**File Types:**
- `MAIN_IMAGE`: Requires **ROLE_ADMIN**
- `DETAIL_IMAGE`: Requires **ROLE_ADMIN**
- `PROFILE_IMAGE`: Can be uploaded by **USER** (for their own profile) or **ADMIN**

**Headers:**
```
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

**Request Body (form-data):**
- `file`: The file to upload (image, video, PDF, etc.)
- `fileType`: One of `MAIN_IMAGE`, `DETAIL_IMAGE`, or `PROFILE_IMAGE`

**Example using cURL:**
```bash
curl -X POST "http://localhost:8080/api/v1/file/upload" \
  -H "Authorization: Bearer <your-token>" \
  -F "file=@/path/to/image.jpg" \
  -F "fileType=MAIN_IMAGE"
```

**Response:**
```json
{
  "success": true,
  "message": "Upload file successfully",
  "status": "CREATED",
  "payload": {
    "fileName": "main_image/550e8400-e29b-41d4-a716-446655440000.jpg",
    "fileUrl": "http://localhost:8080/api/v1/file/view?fileName=main_image/550e8400-e29b-41d4-a716-446655440000.jpg",
    "fileType": "image/jpeg",
    "fileSize": 245678
  },
  "timestamp": "2025-11-28T10:00:00"
}
```

**Note:** Use the `fileUrl` from the response in the `mainImageUrl` field when creating or updating a place.

---

#### 2. View File
**Endpoint:** `GET /api/v1/file/view?fileName={fileName}`  
**Authorization:** ❌ Not Required (Public)

View or download a file by its file name. The file name can contain slashes (e.g., `main_image/uuid.jpg`).

**Query Parameters:**
- `fileName` (required): The file name/path (e.g., `main_image/550e8400-e29b-41d4-a716-446655440000.jpg`)

**Example:**
```
GET /api/v1/file/view?fileName=main_image/550e8400-e29b-41d4-a716-446655440000.jpg
```

**Response:** Returns the file content with appropriate Content-Type header (image/jpeg, image/png, video/mp4, etc.)

---

#### 3. Delete File
**Endpoint:** `DELETE /api/v1/file/delete/{fileName}`  
**Authorization:** ✅ Required (Bearer Token)

Delete a file by its file name.

**File Type Permissions:**
- `main_image/*`: Requires **ROLE_ADMIN**
- `detail_image/*`: Requires **ROLE_ADMIN**
- `profile_image/*`: Can be deleted by **USER** (only their own files) or **ADMIN**

**Headers:**
```
Authorization: Bearer <token>
```

**Example:**
```
DELETE /api/v1/file/delete/main_image/550e8400-e29b-41d4-a716-446655440000.jpg
```

**Response:**
```json
{
  "success": true,
  "message": "File has been deleted successfully",
  "status": "OK",
  "timestamp": "2025-11-28T10:00:00"
}
```

---

## User Roles

The API supports two user roles:

1. **USER**: Regular users who can:
   - Manage their own favorites
   - Upload/delete their own profile images
   - View all public endpoints

2. **ADMIN**: Administrators who can:
   - Create, update, and delete places
   - Upload/delete main images and detail images
   - Upload/delete any profile images
   - All USER permissions

---

## Error Responses

All endpoints return errors in a consistent format:

```json
{
  "success": false,
  "message": "Error message describing what went wrong",
  "status": "BAD_REQUEST",
  "timestamp": "2025-11-28T10:00:00"
}
```

**Common HTTP Status Codes:**
- `200 OK`: Request successful
- `201 CREATED`: Resource created successfully
- `400 BAD_REQUEST`: Invalid request data
- `401 UNAUTHORIZED`: Missing or invalid authentication token
- `403 FORBIDDEN`: Insufficient permissions
- `404 NOT_FOUND`: Resource not found
- `500 INTERNAL_SERVER_ERROR`: Server error

---

## Swagger UI

Interactive API documentation is available at:

```
http://localhost:8080/api/swagger-ui/index.html
```

You can test all endpoints directly from Swagger UI. For protected endpoints, click the "Authorize" button and enter your Bearer token.

---

## Example Workflow

### Creating a Place with Image (Admin)

1. **Login as Admin:**
   ```bash
   POST /api/v1/auth/login
   {
     "email": "admin@example.com",
     "password": "admin123"
   }
   ```
   → Get `accessToken`

2. **Upload Image:**
   ```bash
   POST /api/v1/file/upload
   Headers: Authorization: Bearer <accessToken>
   Form-data:
     - file: image.jpg
     - fileType: MAIN_IMAGE
   ```
   → Get `fileUrl`

3. **Create Place:**
   ```bash
   POST /api/v1/places
   Headers: Authorization: Bearer <accessToken>
   Body: {
     "placeName": "Angkor Wat",
     "description": "Temple complex",
     "lat": 13.4125,
     "longitude": 103.8670,
     "mainImageUrl": "<fileUrl from step 2>"
   }
   ```

### User Adding Favorite

1. **Login as User:**
   ```bash
   POST /api/v1/auth/login
   {
     "email": "user@example.com",
     "password": "user123"
   }
   ```
   → Get `accessToken`

2. **Add Favorite:**
   ```bash
   POST /api/v1/favorites/{placeId}
   Headers: Authorization: Bearer <accessToken>
   ```

3. **View Place with Favorite Status:**
   ```bash
   GET /api/v1/places/{placeId}
   Headers: Authorization: Bearer <accessToken>
   ```
   → Response includes `"isFavorite": true`

---

## Notes

- OTP expires after **2 minutes**
- File uploads are limited to **5MB** per file
- All timestamps are in ISO 8601 format
- UUIDs are used for all IDs
- File names in URLs are automatically URL-encoded

---

## Support

For issues or questions, please refer to the Swagger UI documentation or contact the development team.

