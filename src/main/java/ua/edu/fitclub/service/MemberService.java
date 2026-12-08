package ua.edu.fitclub.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.fitclub.domain.Member;
import ua.edu.fitclub.repository.MemberRepository;
import java.util.List;

@Service
@Transactional
public class MemberService {
    private final MemberRepository repository;
    public MemberService(MemberRepository repository) { this.repository = repository; }
    public Member create(String name, String email) { return repository.save(new Member(name, email)); }
    @Transactional(readOnly = true) public Member get(long id) { return repository.findById(id).orElseThrow(() -> new NotFoundException("Member", id)); }
    @Transactional(readOnly = true) public List<Member> list(String name) {
        return name == null || name.isBlank() ? repository.findAll() : repository.findAllByNameContainingIgnoreCase(name);
    }
    public Member update(long id, String name, String email) { Member m = get(id); m.update(name, email); return m; }
    public void delete(long id) { repository.delete(get(id)); }
}
