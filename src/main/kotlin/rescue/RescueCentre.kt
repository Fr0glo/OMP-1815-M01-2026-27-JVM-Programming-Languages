package rescue

class RescueCentre {
    val cases = mutableListOf<RescueCase>()
    val facilities = mutableListOf<Facility>()
    val equipment = mutableListOf<Equipment>()
    val staff = mutableListOf<Staff>()

    fun addCase(item: RescueCase): String? {
        if (item.reference.isBlank() || item.species.isBlank()) return "Reference and species are required."
        if (item.count < 1) return "Count must be at least 1."
        if (cases.any { it.reference == item.reference }) return "That case reference already exists."
        cases.add(item)
        return null
    }

    fun deleteCase(index: Int) {
        cases.removeAt(index)
    }

    fun addFacility(item: Facility): String? {
        if (item.name.isBlank()) return "Name is required."
        if (item.capacity < 1) return "Capacity must be at least 1."
        if (facilities.any { it.name.equals(item.name, ignoreCase = true) }) return "That facility already exists."
        facilities.add(item)
        return null
    }

    fun deleteFacility(index: Int) {
        facilities.removeAt(index)
    }

    fun addEquipment(item: Equipment): String? {
        if (item.type.isBlank()) return "Equipment type is required."
        if (item.quantity < 1) return "Quantity must be at least 1."
        equipment.add(item)
        return null
    }

    fun deleteEquipment(index: Int) {
        equipment.removeAt(index)
    }

    fun addStaff(item: Staff): String? {
        if (item.name.isBlank()) return "Name is required."
        staff.add(item)
        return null
    }

    fun deleteStaff(index: Int) {
        staff.removeAt(index)
    }
}
