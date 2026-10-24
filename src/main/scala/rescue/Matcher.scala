package rescue

import scala.jdk.CollectionConverters._

case class FacilityNeed(name: String, freeSpace: Int, suitableSpecies: String)
case class EquipmentNeed(kind: String, quantity: Int, availability: String)
case class StaffNeed(name: String, skills: String, availability: String)
case class ResourceMatch(facility: String, equipment: String, staff: String)

object Matcher {
  def find(
      species: String,
      equipmentNeeded: String,
      skillNeeded: String,
      facilities: java.util.List[FacilityNeed],
      equipment: java.util.List[EquipmentNeed],
      staff: java.util.List[StaffNeed]
  ): java.util.List[ResourceMatch] = {
    val places = facilities.asScala.toList.filter { place =>
      place.freeSpace >= 1 && accepts(place.suitableSpecies, species)
    }
    val tools = equipment.asScala.toList.filter { tool =>
      tool.quantity > 0 &&
        available(tool.availability) &&
        (equipmentNeeded.isBlank || tool.kind.equalsIgnoreCase(equipmentNeeded))
    }
    val people = staff.asScala.toList.filter { person =>
      available(person.availability) &&
        (skillNeeded.isBlank || person.skills.toLowerCase.contains(skillNeeded.toLowerCase))
    }
    val found = for {
      place <- places
      tool <- tools
      person <- people
    } yield ResourceMatch(place.name, tool.kind, person.name)
    found.asJava
  }

  private def accepts(suitable: String, species: String): Boolean =
    suitable.split(",").map(_.trim).exists(_.equalsIgnoreCase(species))

  private def available(value: String): Boolean =
    value.equalsIgnoreCase("available")
}
