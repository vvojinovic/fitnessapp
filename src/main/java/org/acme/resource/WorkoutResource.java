package org.acme.resource;

import java.util.List;

import org.acme.entity.Exercise;
import org.acme.entity.Member;
import org.acme.entity.Workout;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/workouts")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class WorkoutResource {

    @Inject
    EntityManager em;

    @POST
    @Transactional
    public Workout create(Workout workout) {
        if (workout.getMember() != null && workout.getMember().getId() != null) {
            Member managedMember = em.find(Member.class, workout.getMember().getId());
            workout.setMember(managedMember);
        }

        if (workout.getExercises() != null) {
            for (Exercise exercise : workout.getExercises()) {
                exercise.setWorkout(workout);
            }
        }

        em.persist(workout);
        return workout;
    }

    @GET
    public List<Workout> getAll() {
        return em.createQuery("from Workout", Workout.class).getResultList();
    }

    @GET
    @Path("/{id}")
    public Workout getById(@PathParam("id") Long id) {
        Workout workout = em.find(Workout.class, id);
        if (workout == null) {
            throw new NotFoundException("Workout nije pronađen");
        }
        return workout;
    }

    @GET
    @Path("/{id}/exercises")
    public List<Exercise> getExercises(@PathParam("id") Long id) {
        return em.createQuery(
                "select e from Exercise e where e.workout.id = :id",
                Exercise.class)
                .setParameter("id", id)
                .getResultList();
    }
}