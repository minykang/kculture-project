package com.kculture.kculture.unlock;

import com.kculture.kculture.card.Card;
import com.kculture.kculture.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UnlockRepository extends JpaRepository<Unlock, UnlockId> {

    boolean existsByUserAndCard(User user, Card card);

    void deleteByCard(Card card);
}
