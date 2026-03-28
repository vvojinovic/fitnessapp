package org.acme.resource;

import java.util.List;

import org.acme.entity.GroupTraining;
import org.acme.entity.Trainer;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

@Path("/trainers")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TrainerResource {

    @Inject
    EntityManager em;

    @POST
    @Transactional
    public Trainer create(Trainer trainer) {
        em.persist(trainer);
        return trainer;
    }

    @GET
    public List<Trainer> getAll() {
        return em.createQuery("from Trainer", Trainer.class).getResultList();
    }

    @GET
    @Path("/search")
    public List<Trainer> searchBySpecialization(@QueryParam("specialization") String specialization) {
        return em.createQuery(
                "select t from Trainer t where lower(t.specialization) like lower(:spec)",
                Trainer.class)
                .setParameter("spec", "%" + specialization + "%")
                .getResultList();
    }

    @GET
    @Path("/{id}/group-trainings")
    public List<GroupTraining> getGroupTrainings(@PathParam("id") Long id) {
        return em.createQuery(
                "select g from GroupTraining g where g.trainer.id = :id",
                GroupTraining.class)
                .setParameter("id", id)
                .getResultList();
    }
}