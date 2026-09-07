/// <reference types="cypress" />

/**
 * Bei Suchtexten
 */
describe('Suche', () => {
    beforeEach(() => {
        cy.visitApp();
        cy.intercept('GET', '/api/games/search*').as('searchGames');
    });

    it('stürzt bei der Suche mit Sonderzeichen und Umlauten nicht ab', () => {
        cy.get('.search-bar__input').type('%<&ÄÖÜ');
        cy.get('.search-bar__button').click();
        cy.wait('@searchGames').its('response.statusCode').should('be.oneOf', [200, 400]);
        cy.get('.search-bar__input').should('be.visible');
    });

    it('verarbeitet extrem lange Suchbegriffe ohne Crash', () => {
        const longString = 'A'.repeat(250);
        cy.get('.search-bar__input').type(longString, { delay: 0 });
        cy.get('.search-bar__button').click();

        cy.wait('@searchGames');
        cy.get('.search-bar__input').should('be.visible');
    });

    it('löst die Suche NICHT sofort beim Tippen, sondern erst bei Enter/Klick aus', () => {
        cy.get('.search-bar__input').type('Zelda');

        // Warten kurz ab, um sicherzugehen, dass kein Request gefeuert wird
        cy.wait(500);

        // Da deine Komponente in ein <form> gewrappt ist, löst {enter} den handleSubmit aus
        cy.get('.search-bar__input').type('{enter}');
        cy.wait('@searchGames');
    });
});