package com.rubdev476.next_ride.catalog;

/**
 * Proyección inmutable (Java {@code record}) que resume un elemento de catálogo (marca o color)
 * junto con la cantidad de vehículos que lo referencian actualmente.
 * Se muestra en el panel {@code /admin/catalogs} para indicar si un elemento está en uso antes de eliminarlo.
 *
 * @param id        identificador del elemento de catálogo.
 * @param name      nombre legible del elemento.
 * @param carsCount número de autos en inventario asociados a este elemento.
 */
public record CatalogItemSummary(Integer id, String name, long carsCount) {
}
