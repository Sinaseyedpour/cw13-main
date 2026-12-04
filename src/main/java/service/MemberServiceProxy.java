package service;

import entity.Member;
import jakarta.persistence.EntityManager;
import repository.LoanRepository;
import repository.MemberRepository;
import util.TransactionManager;

public class MemberServiceProxy extends MemberService{
    public MemberServiceProxy(MemberRepository memberRepository, LoanRepository loanRepository, EntityManager entityManager, TransactionManager transactionManager) {
        super(memberRepository, loanRepository, entityManager, transactionManager);

    }
    @Override
    public void register(Member member){
        transactionManager.execute(
                () -> {
                    super.register(member);
                    return null;
                }
        );

    }


}
