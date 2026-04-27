package by.bsuir.fleet.application.usecase;

public interface CrudUseCase<D, ID> {
    D get(ID id);
}
