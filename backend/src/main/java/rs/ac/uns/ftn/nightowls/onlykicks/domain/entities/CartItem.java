package rs.ac.uns.ftn.nightowls.onlykicks.domain.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "cart_items", uniqueConstraints =
        @UniqueConstraint(name = "uk_cart_stock_item", columnNames = {"cart_id", "shoe_size_stock_id"}))
public class CartItem extends BaseEntity {

    @NotNull
    @Min(1)
    @Column(nullable = false)
    private Integer quantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_id", nullable = false)
    private ShoppingCart cart;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shoe_size_stock_id", nullable = false)
    private ShoeSizeStock shoeSizeStock;

    public CartItem() {
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public ShoppingCart getCart() {
        return cart;
    }

    public void setCart(ShoppingCart cart) {
        this.cart = cart;
    }

    public ShoeSizeStock getShoeSizeStock() {
        return shoeSizeStock;
    }

    public void setShoeSizeStock(ShoeSizeStock shoeSizeStock) {
        this.shoeSizeStock = shoeSizeStock;
    }
}
