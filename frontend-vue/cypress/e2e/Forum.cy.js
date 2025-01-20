/// <reference types="cypress" />

describe('Post Forum - Successful Comment Test', () => {
    beforeEach(() => {
        // Mock de API voor het succesvol plaatsen van een comment
        cy.intercept('POST', '/api/chat/topic/*/comment/post', (req) => {
            req.reply({
                statusCode: 200,
                body: {
                    commentId: 1,
                    commentTitle: req.body.title,
                    commentText: req.body.commentText,
                    createdAt: new Date().toISOString(),
                },
            });
        }).as('postComment');

        // Zet een JWT-token in localStorage om in te loggen
        localStorage.setItem('jwtToken', 'test-jwt-token');

        // Bezoek de pagina met het formulier
        cy.visit('/onderwerp/:onderwerpNummer'); // Pas aan naar de route waar je formulier wordt geladen
    });

    it('should successfully post a comment', () => {
        // Vul de velden in
        cy.get('input[placeholder="Title"]').type('Test Title');
        cy.get('textarea[placeholder="Write your comment here..."]').type('This is a test comment.');

        // Klik op de Post-knop
        cy.get('button[type="submit"]').click();

        // Wacht op de API-respons
        cy.wait('@postComment').then((interception) => {
            // Controleer of de juiste data is verzonden
            expect(interception.request.body).to.deep.equal({
                title: 'Test Title',
                commentText: 'This is a test comment.',
            });

            // Controleer of de API een successtatus retourneerde
            expect(interception.response.statusCode).to.eq(200);
        });

        // Controleer of de succesmelding zichtbaar is
        cy.contains('Success').should('be.visible');
        cy.contains('Comment successfully posted!').should('be.visible');

        // Controleer of de nieuwe comment wordt weergegeven
        cy.contains('Test Title').should('be.visible');
        cy.contains('This is a test comment.').should('be.visible');
    });
});
