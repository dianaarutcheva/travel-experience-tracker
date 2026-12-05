// Keeps a temporary list of travel experiences and lets the app add, view, edit and delete them.
package org.setu.travelexperiencetracker.models

import java.util.concurrent.atomic.AtomicLong
import timber.log.Timber
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File

// Manages experiences and saves them as JSON
class TravelExperienceMemStore(private val file: File) {
    private val experiences = ArrayList<TravelExperienceModel>() // List that holds the travel experiences
    private val lastId = AtomicLong(0L) // Gives each new travel experience its own ID number (starts w 0)

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    init {
        load()  // Load saved experiences when the store starts
    }


    private fun load() {
        if (!file.exists()) return  // Start with an empty list if there is no save file yet

        val type = object : TypeToken<ArrayList<TravelExperienceModel>>() {}.type

        val loaded: ArrayList<TravelExperienceModel> =
            gson.fromJson(file.readText(), type) ?: arrayListOf() // Read the JSON file and turn it into a list

        experiences.clear()
        experiences.addAll(loaded)

        // Use the highest saved ID so the next experience gets a new one
        lastId.set(experiences.maxOfOrNull { it.id } ?: 0L)
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(gson.toJson(experiences)) // Save the updated list to the JSON file
    }





    fun findAll(): List<TravelExperienceModel> {
        return experiences
    }



    fun create(experience: TravelExperienceModel) { // Gives the experience a new ID and adds it to the list
        experience.validate()  // Check the experience before adding it
        experience.id = lastId.incrementAndGet()
        experiences.add(experience)
        save()
    }




    // Finds the existing experience by ID and changes its details
    fun update(experience: TravelExperienceModel): Boolean {
        experience.validate()
        val foundExperience = findOne(experience.id)
        return if (foundExperience != null) {
            foundExperience.title = experience.title
            foundExperience.description = experience.description
            foundExperience.country = experience.country
            foundExperience.city = experience.city
            foundExperience.type = experience.type
            foundExperience.dateVisited = experience.dateVisited
            foundExperience.rating = experience.rating
            foundExperience.latitude = experience.latitude
            foundExperience.longitude = experience.longitude
            foundExperience.imageUri = experience.imageUri
            save()
            true
        } else {
            false
        }
    }


    // Deletes an experience by ID and saves the updated list
    fun delete(id: Long): Boolean {
        Timber.d("Store received delete request, id=%s", id)
        val foundExperience = findOne(id)
        return if (foundExperience != null) {
            experiences.remove(foundExperience)
            save()
            true
        } else {
            false
        }
    }


    // Finds an experience by ID and returns null if there is no match
    fun findOne(id: Long): TravelExperienceModel? {  // Function can return an experience or null if there’s no matching ID
        return experiences.find { experience -> experience.id == id } // Searches the list and returns the first experience whose ID matches
    }
}