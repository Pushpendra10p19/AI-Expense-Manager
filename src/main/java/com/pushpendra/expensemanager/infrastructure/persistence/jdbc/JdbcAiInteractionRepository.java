package com.pushpendra.expensemanager.infrastructure.persistence.jdbc;
import com.pushpendra.expensemanager.domain.model.AiInteraction; import com.pushpendra.expensemanager.domain.repository.AiInteractionRepository;
public final class JdbcAiInteractionRepository implements AiInteractionRepository { private final AiInteractionDao dao; public JdbcAiInteractionRepository(AiInteractionDao dao){this.dao=dao;} public AiInteraction save(AiInteraction value){return dao.insert(value);} }
