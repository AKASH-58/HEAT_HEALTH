package com.heathealth.app.data.model

import com.heathealth.app.data.local.entity.CampusFacilityEntity
import com.heathealth.app.data.local.entity.FacilityEditLogEntity

enum class MapType(val displayName: String, val description: String) {
    DEFAULT("Default", "Standard street vector map"),
    SATELLITE("Satellite", "High-resolution satellite imagery"),
    TERRAIN("Terrain", "Elevation & landscape contours"),
    HYBRID("Hybrid", "Satellite imagery with street & building labels");

    companion object {
        fun fromString(value: String): MapType {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) || it.displayName.equals(value, ignoreCase = true) } ?: DEFAULT
        }
    }
}

enum class FacilityCategory(val displayName: String, val headerTitle: String) {
    DRINKING_WATER("Drinking Water", "Drinking-Water Points"),
    SHADED_AREA("Shaded Area", "Shaded Outdoor Areas"),
    COOL_INDOOR_SPACE("Cool Indoor Space", "Cool Indoor Study Spaces"),
    FIRST_AID("First Aid", "First-Aid Stations"),
    WASHROOM("Washrooms", "Clean Campus Washrooms"),
    STUDY_LOUNGE("Study Lounge", "AC Study Lounges & Quiet Spaces"),
    MEDICAL_FACILITY("Medical Facility", "Campus Health Centers");

    companion object {
        fun fromString(value: String): FacilityCategory {
            return entries.firstOrNull {
                it.displayName.equals(value, ignoreCase = true) ||
                        it.name.equals(value, ignoreCase = true) ||
                        it.displayName.replace(" ", "").equals(value.replace(" ", ""), ignoreCase = true)
            } ?: COOL_INDOOR_SPACE
        }
    }
}

data class FacilityEditLog(
    val id: String,
    val facilityId: String,
    val studentName: String = "Campus Contributor",
    val changedFields: String,
    val summary: String,
    val timestamp: String,
    val isoTimestamp: String,
    val previousStateJson: String? = null,
    val updatedStateJson: String? = null
) {
    fun toEntity(): FacilityEditLogEntity {
        return FacilityEditLogEntity(
            id = id,
            facilityId = facilityId,
            studentName = studentName,
            changedFields = changedFields,
            summary = summary,
            timestamp = timestamp,
            isoTimestamp = isoTimestamp,
            previousStateJson = previousStateJson,
            updatedStateJson = updatedStateJson
        )
    }

    companion object {
        fun fromEntity(entity: FacilityEditLogEntity): FacilityEditLog {
            return FacilityEditLog(
                id = entity.id,
                facilityId = entity.facilityId,
                studentName = entity.studentName,
                changedFields = entity.changedFields,
                summary = entity.summary,
                timestamp = entity.timestamp,
                isoTimestamp = entity.isoTimestamp,
                previousStateJson = entity.previousStateJson,
                updatedStateJson = entity.updatedStateJson
            )
        }
    }
}

data class CampusFacility(
    val id: String,
    val collegeId: String = "col_iisc",
    val name: String,
    val category: FacilityCategory,
    val description: String,
    val buildingName: String = "Main Academic Block",
    val blockWing: String? = null,
    val floorNumber: String = "Ground Floor",
    val roomNumber: String? = null,
    val nearbyLandmark: String? = null,
    val detailedDirections: String? = null,
    val latitude: Double?,
    val longitude: Double?,
    val buildingLocation: String,
    val openingHours: String? = null,
    val accessibilityInfo: String? = null,
    val status: String = "Operational",
    val isVerified: Boolean = true,
    val verificationStatus: String = "VERIFIED",
    val lastVerifiedTimestamp: String = "",
    val createdBy: String = "Campus Member",
    val updatedBy: String = "Campus Member",
    val updatedTimestamp: String = "",
    val contactInfo: String? = null
) {
    fun toEntity(): CampusFacilityEntity {
        return CampusFacilityEntity(
            id = id,
            collegeId = collegeId,
            name = name,
            category = category.displayName,
            description = description,
            buildingName = buildingName,
            blockWing = blockWing,
            floorNumber = floorNumber,
            roomNumber = roomNumber,
            nearbyLandmark = nearbyLandmark,
            detailedDirections = detailedDirections,
            latitude = latitude,
            longitude = longitude,
            buildingLocation = buildingLocation,
            openingHours = openingHours,
            accessibilityInfo = accessibilityInfo,
            status = status,
            isVerified = isVerified,
            verificationStatus = verificationStatus,
            lastVerifiedTimestamp = lastVerifiedTimestamp,
            createdBy = createdBy,
            updatedBy = updatedBy,
            updatedTimestamp = updatedTimestamp,
            contactInfo = contactInfo
        )
    }

    companion object {
        fun fromEntity(entity: CampusFacilityEntity): CampusFacility {
            return CampusFacility(
                id = entity.id,
                collegeId = entity.collegeId,
                name = entity.name,
                category = FacilityCategory.fromString(entity.category),
                description = entity.description,
                buildingName = entity.buildingName,
                blockWing = entity.blockWing,
                floorNumber = entity.floorNumber,
                roomNumber = entity.roomNumber,
                nearbyLandmark = entity.nearbyLandmark,
                detailedDirections = entity.detailedDirections,
                latitude = entity.latitude,
                longitude = entity.longitude,
                buildingLocation = entity.buildingLocation,
                openingHours = entity.openingHours,
                accessibilityInfo = entity.accessibilityInfo,
                status = entity.status,
                isVerified = entity.isVerified,
                verificationStatus = entity.verificationStatus,
                lastVerifiedTimestamp = entity.lastVerifiedTimestamp,
                createdBy = entity.createdBy,
                updatedBy = entity.updatedBy,
                updatedTimestamp = entity.updatedTimestamp,
                contactInfo = entity.contactInfo
            )
        }
    }
}

data class CampusCoolMapUiState(
    val selectedCollege: College = College(
        id = "col_iisc",
        name = "Indian Institute of Science (IISc)",
        city = "Bengaluru",
        address = "CV Raman Rd, Bengaluru, Karnataka 560012",
        latitude = 12.9716,
        longitude = 77.5946,
        isVerified = true
    ),
    val collegesList: List<College> = emptyList(),
    val isCollegeSearchOpen: Boolean = false,
    val collegeSearchQuery: String = "",
    val facilities: List<CampusFacility> = emptyList(),
    val selectedCategory: FacilityCategory? = null,
    val searchQuery: String = "",
    val selectedFacility: CampusFacility? = null,
    val isMapView: Boolean = true,
    val selectedMapType: MapType = MapType.DEFAULT,
    val isMapLayersSheetOpen: Boolean = false,
    val isDirectoryListOpen: Boolean = false,
    val isAddFacilityDialogOpen: Boolean = false,
    val isEditFacilityDialogOpen: Boolean = false,
    val isReportStatusDialogOpen: Boolean = false,
    val isFacilityDetailsDialogOpen: Boolean = false,
    val isEditHistoryDialogOpen: Boolean = false,
    val facilityEditLogs: List<FacilityEditLog> = emptyList(),
    val dataSource: DataSource = DataSource.UNAVAILABLE,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val lastUpdated: String = ""
)
