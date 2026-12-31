package com.vlr.auth.repository;

import com.vlr.auth.model.AuthOutboxEvent;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuthOutboxEventRepository
        extends JpaRepository<AuthOutboxEvent, Long> {

    List<AuthOutboxEvent>
    findTop50ByPublishedFalseOrderByCreatedAtAsc();
}