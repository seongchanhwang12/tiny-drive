package dev.chan.drive.app.hierarchy;

import dev.chan.drive.app.item.domain.CustomMimeTypes;
import dev.chan.drive.app.item.domain.ItemStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;


@Repository
@RequiredArgsConstructor
public class HierarchyRepository {

    private final JdbcClient jdbcClient;

    public List<HierarchyItem> findSelfAndAncestors(final Collection<Long> itemIds) {
        return jdbcClient.sql("""
                        WITH RECURSIVE ancestors AS (
                            SELECT ID,
                                   PARENT_ID,
                                   STATUS
                            FROM item
                            WHERE ID IN (:itemIds)
                        
                            UNION ALL
                        
                            SELECT P.ID,
                                   P.PARENT_ID,
                                   P.STATUS
                            FROM item AS P
                            JOIN ancestors AS A
                              ON P.ID = A.PARENT_ID
                            WHERE P.MIME_TYPE = :folderMimeType
                        )
                        SELECT ID, PARENT_ID, STATUS
                        FROM ancestors
                        """)
                .param("itemIds", itemIds)
                .param("folderMimeType", CustomMimeTypes.FOLDER)
                .query((rs, rowNum) -> new HierarchyItem(
                        rs.getLong("ID"),
                        rs.getObject("PARENT_ID", Long.class),
                        ItemStatus.valueOf(rs.getString("STATUS"))))
                .list();
    }
}
