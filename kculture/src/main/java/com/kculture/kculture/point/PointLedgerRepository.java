package com.kculture.kculture.point;

import com.kculture.kculture.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PointLedgerRepository extends JpaRepository<PointLedger, Long> {
    // 카드 기준으로 포인트 내역 모두 삭제


    @Query("SELECT COALESCE(SUM(p.delta), 0) FROM PointLedger p WHERE p.user = :user")
    Long getUserBalance(User user);


}
