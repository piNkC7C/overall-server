package cn.iocoder.yudao.module.geo.service.author;

import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorSummaryRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.author.GeoAuthorDO;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.author.GeoAuthorMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeoAuthorServiceImplTest {

    @InjectMocks
    private GeoAuthorServiceImpl service;

    @Mock
    private GeoAuthorMapper mapper;

    @Mock
    private GeoArticleMapper articleMapper;

    @Test
    void create_normalizesFieldsIncludingSocialLinks() {
        doAnswer(inv -> {
            GeoAuthorDO author = inv.getArgument(0);
            author.setId(3L);
            return 1;
        }).when(mapper).insert(any(GeoAuthorDO.class));

        GeoAuthorSaveReqVO req = new GeoAuthorSaveReqVO();
        req.setName("  Alice Chen  ");
        req.setEmail("  alice@example.com  ");
        req.setWebsite("  https://alice.dev  ");
        req.setBio("  Industry analyst  ");
        req.setSocialLinks("  https://x.com/alice  ");

        Long id = service.create(req);

        assertEquals(3L, id);
        ArgumentCaptor<GeoAuthorDO> captor = ArgumentCaptor.forClass(GeoAuthorDO.class);
        verify(mapper).insert(captor.capture());
        assertEquals("Alice Chen", captor.getValue().getName());
        assertEquals("alice@example.com", captor.getValue().getEmail());
        assertEquals("https://alice.dev", captor.getValue().getWebsite());
        assertEquals("Industry analyst", captor.getValue().getBio());
        assertEquals("https://x.com/alice", captor.getValue().getSocialLinks());
    }

    @Test
    void getSummary_returnsAuthorAttributionMetrics() {
        when(mapper.selectCount()).thenReturn(5L);
        GeoArticleDO a1 = new GeoArticleDO();
        a1.setAuthorId(1L);
        GeoArticleDO a2 = new GeoArticleDO();
        a2.setAuthorId(1L);
        GeoArticleDO a3 = new GeoArticleDO();
        a3.setAuthorId(2L);
        when(articleMapper.selectAllActive()).thenReturn(List.of(a1, a2, a3));

        GeoAuthorSummaryRespVO summary = service.getSummary();

        assertEquals(5L, summary.getTotalAuthors());
        assertEquals(2L, summary.getActiveAuthors());
        assertEquals(3L, summary.getInactiveAuthors());
        assertEquals(0.6, summary.getAvgArticles());
    }

}
