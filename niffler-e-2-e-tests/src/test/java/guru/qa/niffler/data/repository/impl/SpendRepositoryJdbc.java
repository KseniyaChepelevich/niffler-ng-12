package guru.qa.niffler.data.repository.impl;

import guru.qa.niffler.config.Config;
import guru.qa.niffler.data.dao.CategoryDao;
import guru.qa.niffler.data.dao.SpendDao;
import guru.qa.niffler.data.dao.impl.CategoryDaoJdbc;
import guru.qa.niffler.data.dao.impl.SpendDaoJdbc;
import guru.qa.niffler.data.entity.spend.CategoryEntity;
import guru.qa.niffler.data.entity.spend.SpendEntity;
import guru.qa.niffler.data.repository.SpendRepository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

import static guru.qa.niffler.data.tpl.Connections.holder;


public class SpendRepositoryJdbc implements SpendRepository {

    private final CategoryDao categoryDao = new CategoryDaoJdbc();
    private final SpendDao spendDao = new SpendDaoJdbc();

    private final String SPEND_URL = Config.getInstance().spendJdbcUrl();

    @Override
    public SpendEntity create(SpendEntity spend) {
        CategoryEntity category = spend.getCategory();

        if (category.getId() == null) {
            // Ищем категорию в базе по имени и пользователю
            Optional<CategoryEntity> existingCategory = categoryDao.findAllByUsernameAndCategoryName(
                    category.getUsername(),
                    category.getName()
            );

            if (existingCategory.isPresent()) {
                // Если нашлась — используем её
                spend.setCategory(existingCategory.get());
            } else {
                // Если не нашлась — создаем новую
                spend.setCategory(categoryDao.create(category));
            }
        }
        return spendDao.create(spend);
    }

    @Override
    public SpendEntity update(SpendEntity spend) {
        return spendDao.update(spend);
    }

    @Override
    public CategoryEntity createCategory(CategoryEntity category) {
        return categoryDao.create(category);
    }

    @Override
    public Optional<CategoryEntity> findCategoryById(UUID id) {
        return categoryDao.findCategoryById(id);
    }

    @Override
    public Optional<CategoryEntity> findCategoryByUsernameAndCategoryName(String username, String name) {
        return categoryDao.findAllByUsernameAndCategoryName(username, name);
    }

    @Override
    public Optional<SpendEntity> findById(UUID id) {
        return spendDao.findSpendById(id);
    }

    @Override
    public Optional<SpendEntity> findByUsernameAndSpendDescription(String username, String description) {
        return spendDao.findSpendByUsernameAndDescription(username, description);
    }

    @Override
    public void remove(SpendEntity spend) {
        spendDao.delete(spend);
    }

    @Override
    public void removeCategory(CategoryEntity category) {
        categoryDao.delete(category);

    }

    @Override
    public CategoryEntity updateCategory(CategoryEntity category) {
        try (PreparedStatement ps = holder(SPEND_URL).connection().prepareStatement(
                """
                      UPDATE "category"
                        SET name     = ?,
                            archived = ?
                        WHERE id = ?
                    """);
        ) {
            ps.setString(1, category.getName());
            ps.setBoolean(2, category.isArchived());
            ps.setObject(3, category.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return category;
    }
}
