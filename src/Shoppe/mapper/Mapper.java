package Shoppe.mapper;


public interface Mapper<E, D> {
    D toDTO(E entidade);
    E toEntity(D dto);
}