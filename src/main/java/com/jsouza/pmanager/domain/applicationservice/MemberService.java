package com.jsouza.pmanager.domain.applicationservice;

import com.jsouza.pmanager.domain.entity.Member;
import com.jsouza.pmanager.domain.exceptions.DuplicateMemberException;
import com.jsouza.pmanager.domain.exceptions.MemberNotFoundException;
import com.jsouza.pmanager.domain.repository.MemberRepository;
import com.jsouza.pmanager.infrastructure.dto.SaveMemberDataDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    @Transactional
    public Member createMember (SaveMemberDataDTO saveMemberData) {
        if(existsMemberWithEmail(saveMemberData.getEmail(), null)){
            throw new DuplicateMemberException(saveMemberData.getEmail());
        }

        Member member = Member
                .builder()
                .name(saveMemberData.getName())
                .email(saveMemberData.getEmail())
                .secret(UUID.randomUUID().toString())
                .deleted(false)
                .build();

        memberRepository.save(member);

        return member;
    }

    public Member loadMemberById (String memberId) {
        return memberRepository
                .findByIdAndDeleted(memberId, false)
                .orElseThrow(()-> new MemberNotFoundException(memberId));
    }

    @Transactional
    public void deleteMember (String memberId) {
        Member member = loadMemberById(memberId);
        member.setDeleted(true);
    }

    @Transactional
    public Member updateMember (String memberID, SaveMemberDataDTO saveMemberData) {
        if(existsMemberWithEmail(saveMemberData.getEmail(), memberID)){
            throw new DuplicateMemberException(saveMemberData.getEmail());
        }

        Member member = loadMemberById(memberID);
        member.setName(saveMemberData.getName());
        member.setEmail(saveMemberData.getEmail());

        return member;
    }

    public List<Member> findMembers (String email) {
        List<Member> members;

        if (Objects.isNull(email)) {
            members = memberRepository.findAllNotDeleted()
            ;
        } else {
            members = memberRepository
                    .findByEmailAndDeleted(email, false)
                    .map(List::of)
                    .orElse(List.of());
        }

        return members;
    }

    private boolean existsMemberWithEmail (String memberEmail, String idToExclude) {
        return memberRepository
                .findByEmailAndDeleted(memberEmail, false)
                .filter(m -> !Objects.equals(m.getEmail(), idToExclude))
                .isPresent();

    }
}
