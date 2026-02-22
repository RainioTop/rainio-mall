package top.rainio.user.convert;

import org.mapstruct.Mapper;
import top.rainio.common.convert.MapStructConvert;
import top.rainio.common.dto.user.UserRegisterDTO;
import top.rainio.common.dto.user.UserDTO;
import top.rainio.user.entity.User;


public class UserConverts {

    @Mapper(componentModel = "spring")
    public interface UserConvert extends MapStructConvert<User, UserDTO> {
    }

    @Mapper(componentModel = "spring")
    public interface UserRegisterConvert extends MapStructConvert<User, UserRegisterDTO> {
    }

}

