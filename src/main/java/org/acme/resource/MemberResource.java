package org.acme.resource;

import java.util.List;

import org.acme.entity.Member;
import org.acme.entity.Workout;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

@Path("/members")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class MemberResource {

    @Inject
    EntityManager em;

    @POST
    @Transactional
    public Member create(Member member) {
        em.persist(member);
        return member;
    }

    @GET
    public List<Member> getAll() {
        return em.createQuery("from Member", Member.class).getResultList();
    }

    @GET
    @Path("/{id}")
    public Member getById(@PathParam("id") Long id) {
        Member member = em.find(Member.class, id);
        if (member == null) {
            throw new NotFoundException("Member nije pronađen");
        }
        return member;
    }

    @GET
    @Path("/search")
    public List<Member> searchByName(@QueryParam("name") String name) {
        return em.createQuery(
                "select m from Member m where lower(m.fullName) like lower(:name)",
                Member.class)
                .setParameter("name", "%" + name + "%")
                .getResultList();
    }

    @GET
    @Path("/{id}/workouts")
    public List<Workout> getWorkoutsByMember(@PathParam("id") Long id) {
        return em.createQuery(
                "select w from Workout w where w.member.id = :id",
                Workout.class)
                .setParameter("id", id)
                .getResultList();
    }
}