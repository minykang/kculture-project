package com.kculture.kculture.onboarding.repo;

import com.kculture.kculture.onboarding.model.UserPref;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserPrefRepository extends JpaRepository<UserPref, Long> {

    @Query("select u from UserPref u where u.userId=:userId and u.namespace=:namespace and u.key=:key")
    Optional<UserPref> findOne(Long userId, String namespace, String key);
    // com.kculture.kculture.onboarding.repo.UserPrefRepository
    @Query("select count(u) from UserPref u " +
            "where u.userId=:userId and u.namespace='beauty' and u.key='skin_type' and u.valueText is not null")
    long countBeautySkinType(long userId);

    @Query("select count(u) from UserPref u " +
            "where u.userId=:userId and u.namespace='food' and (u.key='spicy' or u.key='diet')")
    long countFoodAnswers(long userId);

    @Query("select count(u) from UserPref u " +
            "where u.userId=:userId and u.namespace='travel' and " +
            "u.key in ('mountain','sea','river','lake','city','history','shopping','nightview')")
    long countTravelAnswers(long userId);

}
