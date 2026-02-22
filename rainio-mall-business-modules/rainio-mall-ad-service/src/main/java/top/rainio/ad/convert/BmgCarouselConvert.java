package top.rainio.ad.convert;

import org.mapstruct.Mapper;
import top.rainio.ad.entity.BmgCarousel;
import top.rainio.common.dto.ad.BmgCarouselDTO;
import top.rainio.common.convert.MapStructConvert;

@Mapper(componentModel = "spring")
public interface BmgCarouselConvert extends MapStructConvert<BmgCarousel, BmgCarouselDTO> {
}
