package com.qqmu.muopt.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** HAVING 下推的安全边界：引用 SELECT 别名的条件不能进 WHERE。 */
class LocalRewriteServiceTest {

    /** 数据源为空时只会跳过 SELECT * 展开，不影响 HAVING 规则。 */
    private final LocalRewriteService service = new LocalRewriteService(null);

    @Test
    void keepsHavingConditionThatReferencesSelectAlias() {
        String sql = "SELECT a + 1 AS x, SUM(b) FROM t GROUP BY a HAVING x > 5";
        LocalRewriteService.RewriteOutcome out = service.tryRewrite(sql);
        if (out != null) {
            assertFalse(out.getRewrittenSql().contains("WHERE x > 5"),
                    "别名下推到 WHERE 会变成 Unknown column: " + out.getRewrittenSql());
        }
    }

    @Test
    void pushesHavingConditionOnGroupedColumn() {
        String sql = "SELECT a, SUM(b) FROM t GROUP BY a HAVING a > 5";
        LocalRewriteService.RewriteOutcome out = service.tryRewrite(sql);
        assertNotNull(out, "分组列上的 HAVING 条件应能安全下推");
        assertTrue(out.getRewrittenSql().contains("WHERE a > 5"), out.getRewrittenSql());
        assertFalse(out.getRewrittenSql().contains("HAVING"), out.getRewrittenSql());
    }
}
