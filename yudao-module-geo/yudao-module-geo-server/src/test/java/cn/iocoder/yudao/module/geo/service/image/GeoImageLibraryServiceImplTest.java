package cn.iocoder.yudao.module.geo.service.image;

import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibraryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibrarySummaryRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeoImageLibraryServiceImplTest {

    @InjectMocks
    private GeoImageLibraryServiceImpl libraryService;

    @Mock
    private GeoImageLibraryMapper libraryMapper;
    @Mock
    private GeoImageMapper imageMapper;

    @Test
    void update_doesNotResetImageCount() {
        GeoImageLibraryDO existing = new GeoImageLibraryDO();
        existing.setId(1L);
        existing.setName("Old");
        existing.setImageCount(12);
        when(libraryMapper.selectById(1L)).thenReturn(existing);

        GeoImageLibrarySaveReqVO req = new GeoImageLibrarySaveReqVO();
        req.setId(1L);
        req.setName("  Product Shots  ");
        req.setDescription("  Hero banners  ");

        libraryService.update(req);

        ArgumentCaptor<GeoImageLibraryDO> captor = ArgumentCaptor.forClass(GeoImageLibraryDO.class);
        verify(libraryMapper).updateById(captor.capture());
        assertEquals("Product Shots", captor.getValue().getName());
        assertEquals("Hero banners", captor.getValue().getDescription());
        assertNull(captor.getValue().getImageCount());
    }

    @Test
    void getSummary_aggregatesCountsAndTotalSize() {
        GeoImageLibraryDO lib1 = new GeoImageLibraryDO();
        lib1.setId(1L);
        GeoImageLibraryDO lib2 = new GeoImageLibraryDO();
        lib2.setId(2L);
        when(libraryMapper.selectList()).thenReturn(List.of(lib1, lib2));

        GeoImageDO img1 = new GeoImageDO();
        img1.setId(10L);
        img1.setLibraryId(1L);
        img1.setFileSize(1024L);
        GeoImageDO img2 = new GeoImageDO();
        img2.setId(11L);
        img2.setLibraryId(1L);
        img2.setFileSize(2048L);
        GeoImageDO img3 = new GeoImageDO();
        img3.setId(12L);
        img3.setLibraryId(2L);
        img3.setFileSize(4096L);
        when(imageMapper.selectListByLibraryIds(any())).thenReturn(List.of(img1, img2, img3));

        GeoImageLibrarySummaryRespVO summary = libraryService.getSummary();

        assertEquals(2L, summary.getTotalLibraries());
        assertEquals(3L, summary.getTotalImages());
        assertEquals(7168L, summary.getTotalSize());
        assertEquals(1.5, summary.getAvgImages());
    }

    @Test
    void getResp_enrichesCountTotalSizeAndLatestTime() {
        GeoImageLibraryDO lib = new GeoImageLibraryDO();
        lib.setId(5L);
        lib.setName("Catalog");
        when(libraryMapper.selectById(5L)).thenReturn(lib);

        LocalDateTime t1 = LocalDateTime.of(2026, 4, 1, 10, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 4, 2, 12, 30);
        GeoImageDO img1 = new GeoImageDO();
        img1.setId(1L);
        img1.setLibraryId(5L);
        img1.setFileSize(500L);
        img1.setCreateTime(t1);
        GeoImageDO img2 = new GeoImageDO();
        img2.setId(2L);
        img2.setLibraryId(5L);
        img2.setFileSize(1500L);
        img2.setCreateTime(t2);
        when(imageMapper.selectListByLibraryIds(any())).thenReturn(List.of(img1, img2));

        GeoImageLibraryRespVO resp = libraryService.getResp(5L);

        assertEquals(2, resp.getImageCount());
        assertEquals(2000L, resp.getTotalSize());
        assertEquals(t2, resp.getLatestImageTime());
    }

    @Test
    void delete_cascadesImages() {
        GeoImageLibraryDO lib = new GeoImageLibraryDO();
        lib.setId(9L);
        when(libraryMapper.selectById(9L)).thenReturn(lib);

        libraryService.delete(9L);

        verify(imageMapper).delete(any());
        verify(libraryMapper).deleteById(9L);
    }

}
