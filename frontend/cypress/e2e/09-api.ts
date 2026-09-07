/// <reference types="cypress" />

describe('Netzwerk- und Serverfehler', () => {
    const uniqueSuffix = () => Date.now().toString();

    it('zeigt eine Fehlermeldung, wenn das initiale Laden der Spiele fehlschlägt (Status 500)', () => {
        cy.intercept('GET', '/api/games', {
            statusCode: 500,
            body: { error: 'Internal Server Error' }
        }).as('getGamesError');

        cy.visit('/');
        cy.wait('@getGamesError');

        cy.get('.home-page__error').should('be.visible');
        cy.get('.game-card').should('not.exist');
    });

    it('zeigt eine Fehlermeldung, wenn die Suche auf einen Serverfehler (500) läuft', () => {
        cy.visitApp();

        cy.intercept('GET', '/api/games/search*', {
            statusCode: 500
        }).as('searchGamesError');

        cy.get('.search-input').type('Witcher{enter}');
        cy.wait('@searchGamesError');

        cy.get('.home-page__error').should('be.visible');
    });

    it('zeigt einen Fehlerbanner und erstellt das Spiel NICHT in der Liste bei einem Netzwerkfehler (POST)', () => {
        cy.visitApp();
        const title = `Network Error Test ${uniqueSuffix()}`;

        cy.openAddGameForm();
        cy.fillGameForm({ title });

        cy.intercept('POST', '/api/games', { forceNetworkError: true }).as('postNetworkError');
        cy.get('.game-form__btn--submit').click();
        cy.wait('@postNetworkError');

        cy.get('.game-form').should('be.visible');
        cy.get('.home-page__error').should('be.visible');
        cy.contains('.game-card__title', title).should('not.exist');
    });
});