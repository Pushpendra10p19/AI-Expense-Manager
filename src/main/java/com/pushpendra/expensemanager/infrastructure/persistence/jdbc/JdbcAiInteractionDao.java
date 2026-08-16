package com.pushpendra.expensemanager.infrastructure.persistence.jdbc;
import com.pushpendra.expensemanager.domain.exception.DomainException; import com.pushpendra.expensemanager.domain.model.AiInteraction; import java.sql.*;
public final class JdbcAiInteractionDao implements AiInteractionDao { private final JdbcConnectionManager db; public JdbcAiInteractionDao(JdbcConnectionManager db){this.db=db;} public AiInteraction insert(AiInteraction v){String q="INSERT INTO ai_interactions(user_id,interaction_type,input_redacted,output_json,model_name,status) VALUES(?,?,?,?,?,?)";try(Connection c=db.getConnection();PreparedStatement s=c.prepareStatement(q,Statement.RETURN_GENERATED_KEYS)){s.setLong(1,v.userId());s.setString(2,v.type().name());s.setString(3,v.redactedInput());s.setString(4,toJsonString(v.outputJson()));s.setString(5,v.modelName());s.setString(6,v.status().name());s.executeUpdate();try(ResultSet k=s.getGeneratedKeys()){k.next();return new AiInteraction(k.getLong(1),v.userId(),v.type(),v.redactedInput(),v.outputJson(),v.modelName(),v.status(),v.createdAt());}}catch(SQLException e){throw new DomainException("Unable to save AI interaction",e);}}

    private static String toJsonString(String value) {
        if (value == null) return "null";
        StringBuilder b = new StringBuilder(value.length() + 2);
        b.append('"');
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\b' -> b.append("\\b");
                case '\f' -> b.append("\\f");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                case '\t' -> b.append("\\t");
                default -> {
                    if (ch < 0x20) b.append(String.format("\\u%04x", (int) ch));
                    else b.append(ch);
                }
            }
        }
        return b.append('"').toString();
    }
 }
