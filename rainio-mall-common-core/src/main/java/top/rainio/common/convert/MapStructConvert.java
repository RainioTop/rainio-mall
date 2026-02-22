package top.rainio.common.convert;

import org.mapstruct.BeanMapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * MapStruct通用对象转换泛型父接口
 * 统一封装单对象/集合转换方法，规范项目对象映射规则，所有业务转换接口需继承此接口
 *
 * @param <S> 源对象：Entity/DO/PO等持久层/数据层对象
 * @param <T> 目标对象：DTO/VO/BO等业务层/展示层对象
 * @author Rainio
 * @version 1.0.0
 */
public interface MapStructConvert<S, T> {

    /**
     * 源对象转目标对象（单对象）
     *
     * @param source 源对象（可为null，返回null）
     * @return 目标对象
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    T toTarget(S source);

    /**
     * 目标对象转源对象（单对象）
     *
     * @param target 目标对象（可为null，返回null）
     * @return 源对象
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    S toSource(T target);

    /**
     * 源对象List集合转目标对象List集合
     * MapStruct自动生成硬编码实现，内部调用toTarget(S)
     *
     * @param sourceList 源集合（可为null/空，返回空集合）
     * @return 目标List集合
     */
    List<T> toTargetList(List<S> sourceList);

    /**
     * 源对象Set集合转目标对象Set集合
     *
     * @param sourceSet 源集合（可为null/空，返回空集合）
     * @return 目标Set集合
     */
    default Set<T> toTargetSet(Set<S> sourceSet) {
        if (sourceSet == null || sourceSet.isEmpty()) {
            return Set.of();
        }
        return sourceSet.stream().map(this::toTarget).collect(Collectors.toSet());
    }
}
