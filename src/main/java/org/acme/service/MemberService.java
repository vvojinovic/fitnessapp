package org.acme.service;

import org.acme.entity.Member;
import org.acme.repository.MemberRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class MemberService {

    @Inject
    MemberRepository memberRepository;

    @Transactional
    public Member save(Member member) {
        memberRepository.persist(member);
        return member;
    }

    public List<Member> findAll() {
        return memberRepository.listAll();
    }
}