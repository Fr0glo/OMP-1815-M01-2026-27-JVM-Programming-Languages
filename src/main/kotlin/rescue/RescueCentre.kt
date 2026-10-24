package rescue

import java.io.File

class RescueCentre(val file: File) {
    val cases = mutableListOf<RescueCase>()
    val animals = mutableListOf<Animal>()
    val facilities = mutableListOf<Facility>()
    val equipment = mutableListOf<Equipment>()
    val staff = mutableListOf<Staff>()

    fun load() {
        if (!file.exists()) {
            examples()
            save()
            return
        }
        cases.clear()
        animals.clear()
        facilities.clear()
        equipment.clear()
        staff.clear()
        for (raw in file.readLines()) {
            if (raw.isBlank()) continue
            val fields = readFields(raw)
            when (fields[0]) {
                "CASE" -> cases.add(
                    RescueCase(fields[1], fields[2], fields[3], fields[4], fields[5].toInt(), fields[6], fields[7], fields[8], fields[9], fields[10])
                )
                "ANIMAL" -> animals.add(
                    Animal(
                        fields[1], fields[2], fields[3], fields[4], fields[5], fields[6], fields[7], fields[8],
                        if (fields.size > 9) fields[9] else ""
                    )
                )
                "FACILITY" -> facilities.add(
                    Facility(fields[1], fields[2], fields[3].toInt(), fields[4], fields[5])
                )
                "EQUIPMENT" -> equipment.add(
                    Equipment(fields[1], fields[2].toInt(), fields[3], fields[4])
                )
                "STAFF" -> staff.add(
                    Staff(fields[1], fields[2], fields[3], fields[4])
                )
                else -> error("Could not read this line: $raw")
            }
        }
    }

    fun save() {
        val lines = mutableListOf<String>()
        for (item in cases) {
            lines.add(writeLine("CASE", item.reference, item.date, item.location, item.species, item.count.toString(), item.condition, item.assessment, item.requiredCare, item.status, item.notes))
        }
        for (item in animals) {
            lines.add(writeLine("ANIMAL", item.name, item.species, item.condition, item.care, item.resources, item.caseReference, item.facility, item.status, item.skill))
        }
        for (item in facilities) {
            lines.add(writeLine("FACILITY", item.name, item.location, item.capacity.toString(), item.suitableSpecies, item.available))
        }
        for (item in equipment) {
            lines.add(writeLine("EQUIPMENT", item.type, item.quantity.toString(), item.location, item.availability))
        }
        for (item in staff) {
            lines.add(writeLine("STAFF", item.name, item.role, item.skills, item.availability))
        }
        file.writeText(lines.joinToString("\n"))
    }

    fun addCase(item: RescueCase): String? {
        if (item.reference.isBlank() || item.species.isBlank()) return "Reference and species are required."
        if (item.count < 1) return "Count must be at least 1."
        if (cases.any { it.reference == item.reference }) return "That case reference already exists."
        cases.add(item)
        save()
        return null
    }

    fun deleteCase(index: Int): String? {
        val reference = cases[index].reference
        if (animals.any { it.caseReference == reference }) return "Remove the animals on this case first."
        cases.removeAt(index)
        save()
        return null
    }

    fun addAnimal(item: Animal): String? {
        if (item.name.isBlank() || item.species.isBlank()) return "Name and species are required."
        if (cases.none { it.reference == item.caseReference }) {
            return "No rescue case with reference ${item.caseReference}."
        }
        if (item.facility.isNotBlank()) {
            val facility = facilities.find { it.name.equals(item.facility, ignoreCase = true) }
            if (facility == null) return "No facility named ${item.facility}."
            val allowed = facility.suitableSpecies.split(",").any { it.trim().equals(item.species, ignoreCase = true) }
            if (!allowed) return "${facility.name} cannot take a ${item.species}."
            val used = animals.count { it.facility.equals(facility.name, ignoreCase = true) }
            if (used >= facility.capacity) return "${facility.name} is full."
        }
        animals.add(item)
        save()
        return null
    }

    fun deleteAnimal(index: Int) {
        animals.removeAt(index)
        save()
    }

    fun addFacility(item: Facility): String? {
        if (item.name.isBlank()) return "Name is required."
        if (item.capacity < 1) return "Capacity must be at least 1."
        if (facilities.any { it.name.equals(item.name, ignoreCase = true) }) return "That facility already exists."
        facilities.add(item)
        save()
        return null
    }

    fun deleteFacility(index: Int): String? {
        val name = facilities[index].name
        if (animals.any { it.facility.equals(name, ignoreCase = true) }) return "Move the animals out of this facility first."
        facilities.removeAt(index)
        save()
        return null
    }

    fun addEquipment(item: Equipment): String? {
        if (item.type.isBlank()) return "Equipment type is required."
        if (item.quantity < 1) return "Quantity must be at least 1."
        equipment.add(item)
        save()
        return null
    }

    fun deleteEquipment(index: Int) {
        equipment.removeAt(index)
        save()
    }

    fun addStaff(item: Staff): String? {
        if (item.name.isBlank()) return "Name is required."
        staff.add(item)
        save()
        return null
    }

    fun deleteStaff(index: Int) {
        staff.removeAt(index)
        save()
    }

    private fun examples() {
        facilities.add(Facility("Small mammals", "Block A", 4, "Hedgehog, Fox", "indoor pens"))
        facilities.add(Facility("Bird aviary", "Garden", 6, "Bird, Robin, Pigeon", "outdoor flights"))
        facilities.add(Facility("Fox pen", "Yard", 2, "Fox", "outdoor run"))
        equipment.add(Equipment("Heat lamp", 3, "Small mammals", "available"))
        equipment.add(Equipment("Carrier", 5, "Store", "available"))
        staff.add(Staff("Amina Khan", "Vet", "wildlife first aid", "available"))
        staff.add(Staff("Tom Reed", "Keeper", "feeding and cleaning", "available"))
        cases.add(RescueCase("WR-104", "14/01/2025", "Greenwich Park", "Hedgehog", 1, "injured", "bleeding foot", "warmth and rest", "open", "found by a jogger"))
        cases.add(RescueCase("WR-188", "03/03/2025", "Blackheath", "Fox", 1, "thin", "dehydration", "fluids and a quiet pen", "in care", ""))
        cases.add(RescueCase("WR-256", "27/04/2025", "Deptford", "Pigeon", 1, "grounded", "wing check", "box and food", "open", "window strike"))
        cases.add(RescueCase("WR-301", "19/06/2025", "Woolwich", "Fox", 1, "limping", "leg injury", "pain relief and rest", "open", ""))
        cases.add(RescueCase("WR-344", "11/08/2025", "Charlton", "Hedgehog", 1, "cold", "weak", "heat lamp", "in care", ""))
        cases.add(RescueCase("WR-390", "08/09/2025", "Maze Hill", "Bird", 2, "shocked", "no obvious break", "quiet aviary", "open", ""))
        cases.add(RescueCase("WR-441", "02/11/2025", "Greenwich Park", "Hedgehog", 1, "injured", "cut paw", "clean and rest", "in care", ""))
        cases.add(RescueCase("WR-467", "17/11/2025", "Blackheath", "Robin", 1, "grounded", "window strike", "quiet aviary", "open", ""))
        cases.add(RescueCase("WR-490", "23/11/2025", "Woolwich", "Fox", 1, "thin", "underweight", "food and fluids", "open", ""))
        animals.add(Animal("H1", "Hedgehog", "injured", "warmth and rest", "Heat lamp", "WR-104", "Small mammals", "in care", "wildlife first aid"))
        animals.add(Animal("F1", "Fox", "thin", "fluids", "Carrier", "WR-188", "Fox pen", "in care", "feeding"))
        animals.add(Animal("H2", "Hedgehog", "cold", "heat", "Heat lamp", "WR-344", "Small mammals", "in care", "wildlife first aid"))
        animals.add(Animal("R1", "Robin", "grounded", "quiet", "Carrier", "WR-467", "Bird aviary", "in care", "feeding"))
    }
}

private fun writeLine(vararg parts: String) = parts.joinToString("|") { plain(it) }

private fun plain(value: String) = value.replace("\\", "\\\\").replace("|", "\\|").replace("\n", "\\n")

private fun readFields(line: String): List<String> {
    val parts = mutableListOf<String>()
    val current = StringBuilder()
    var index = 0
    while (index < line.length) {
        if (line[index] == '\\' && index + 1 < line.length) {
            val next = line[index + 1]
            if (next == 'n') current.append('\n') else current.append(next)
            index += 2
        } else if (line[index] == '|') {
            parts.add(current.toString())
            current.clear()
            index++
        } else {
            current.append(line[index])
            index++
        }
    }
    parts.add(current.toString())
    return parts
}
