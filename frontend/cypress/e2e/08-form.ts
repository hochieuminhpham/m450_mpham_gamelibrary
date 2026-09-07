/// <reference types="cypress" />


describe('Form', () => {
    const uniqueSuffix = () => Date.now().toString();

    beforeEach(() => {
        cy.visitApp();
    });

    it('verwirft Änderungen, wenn der Bearbeiten-Vorgang abgebrochen wird', () => {
        const title = `Cancel Test ${uniqueSuffix()}`;
        const desc = 'Originale Beschreibung';

        cy.openAddGameForm();
        cy.fillGameForm({ title, description: desc, releaseDate: '2020-01-01' });
        cy.intercept('POST', '/api/games').as('createGame');
        cy.get('.game-form__btn--submit').click();
        cy.wait('@createGame');

        cy.contains('.game-card', title).within(() => {
            cy.get('.game-card__btn--edit').click();
        });
        cy.fillGameForm({ description: 'Geänderte Beschreibung, die nie gespeichert wird!' });

        cy.get('.game-form__btn--cancel').click();
        cy.get('.game-form').should('not.exist');

        cy.contains('.game-card', title).within(() => {
            cy.get('.game-card__description').should('contain.text', desc);
            cy.get('.game-card__description').should('not.contain.text', 'Geänderte Beschreibung');
        });

        cy.deleteGameByTitle(title);
    });

    it('zeigt den "No Image", wenn eine ungültige URL verwendet wird', () => {
        const title = `Broken Image ${uniqueSuffix()}`;
        cy.openAddGameForm();
        cy.fillGameForm({ title, imageUrl: 'https://example.com/nope.jpg', releaseDate: '2023-10-10' });
        cy.intercept('POST', '/api/games').as('createGame');
        cy.get('.game-form__btn--submit').click();
        cy.wait('@createGame');

        cy.contains('.game-card', title).within(() => {
            // Wenn der Fallback in der GameCard greift, verschwindet das img oder ein Span erscheint
            cy.contains('No Image', { matchCase: false }).should('be.visible');
        });
        cy.deleteGameByTitle(title);
    });

    it('zeigt den "No Image", wenn gar keine URL angegeben wird', () => {
        const title = `No Image ${uniqueSuffix()}`;
        cy.openAddGameForm();
        cy.fillGameForm({ title, releaseDate: '2023-10-10' });
        cy.intercept('POST', '/api/games').as('createGame');
        cy.get('.game-form__btn--submit').click();
        cy.wait('@createGame');

        cy.contains('.game-card', title).within(() => {
            cy.contains('No Image', { matchCase: false }).should('be.visible');
        });
        cy.deleteGameByTitle(title);
    });
});