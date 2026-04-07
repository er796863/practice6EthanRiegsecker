<!DOCTYPE html>
<html>

    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

    <head>
        <meta charset="utf-8">
        <title>Murach's Java Servlets and JSP</title>
        <link rel="stylesheet" href="styles/main.css" type="text/css"/>
    </head>
    <table>

        <tr>
            <th>title</th>
            <th>director</th>
            <th>year</th>
        </tr>
        <c:forEach var="movie" items="${movies}">
            <tr>
                <td>${movie.value.title}</td>
                <td>${movie.value.director}</td>
                <td>${movie.value.year}</td>
            </tr>
        </c:forEach>

    </table>

    <br>
    <br>

    <div>

        <h1 id="jsDisplay"> </h1>
    </div>

    <div>
        <p>This button posts a user.</p>
        <input type="button" id="postHardCodedUser" value="POST Hardcoded User">
    </div>


    <ol>

        <li>


            <div>
                <p>This button posts a review with reviewID 0, movieID 1, userID 1 and rating 1.</p>
                <input type="button" id="postHardCoded" value="POST Hardcoded Review">
            </div>
        </li>

        <li>
            <div id="postSpecific">
                <p>Post a review selecting a user and movie:</p>
                <select name="movieID" id="movieID">
                    <option value="1">The Movie Title</option>
                    <option value="2">The Movie Title2</option>          
                </select>
                <select name="userID" id="userID">
                    <option value="1">Username 1</option>
                    <option value="2">UserName 2</option>          
                </select> 
                <select name="rating" id="rating">
                    <option value="1">1</option>
                    <option value="10">10</option>          
                </select>   

                <input type="button" id="postReview" value="POST Review">

            </div>
        </li>

        <li>
            <div>
                <p>Select a review to delete:</p>
                <select name="reviewID" id="reviewID">
                    <option value="1">MOVIE TITLE rated REVIEW VALUE</option>
                    <option value="2">MOVIE TITLE rated REVIEW VALUE</option>          
                </select>

                <input type="button" id="deleteReview" value="Delete Review">

            </div>
        </li>




    </ol>


    <script>
        document.addEventListener("DOMContentLoaded", () => {

            document.querySelector("#deleteReview").addEventListener("click", () => {
                let reviewID = document.querySelector("#reviewID").value;
                console.log(reviewID);


                fetch('API/reviews/' + reviewID, {
                    method: 'DELETE',
                    headers: {
                        'Content-type': 'application/json; charset=UTF-8',
                    },
                })
                        .then((response) => response.json())
                        .then((json) => console.log(json));
            });

            document.querySelector("#postReview").addEventListener("click", () => {
                let movieID = document.querySelector("#movieID").value;
                let userID = document.querySelector("#userID").value;
                let rating = document.querySelector("#rating").value;


                fetch('API/reviews', {
                    method: 'POST',
                    body: JSON.stringify({
                        ratingID: 0,
                        movieID: movieID,
                        userID: userID,
                        rating: rating,
                    }),
                    headers: {
                        'Content-type': 'application/json; charset=UTF-8',
                    },
                })
                        .then((response) => response.json())
                        .then((json) => console.log(json));
            });

            document.querySelector("#postHardCoded").addEventListener("click", () => {
                fetch('API/reviews', {
                    method: 'POST',
                    body: JSON.stringify({
                        ratingID: 0,
                        movieID: 1,
                        userID: 1,
                        rating: 1,
                    }),
                    headers: {
                        'Content-type': 'application/json; charset=UTF-8',
                    },
                })
                        .then((response) => response.json())
                        .then((json) => console.log(json));
            });
            document.querySelector("#postHardCodedUser").addEventListener("click", () => {

                fetch('API/users/', {
                    method: 'POST',
                    body: JSON.stringify({
                        email: 'test3@test.test',
                        firstName: 'Test3',
                        lastName: 'TestSurname3',
                        username: 'testUser3',
                        hash: "44a7d44e2e8506b959b0257bd5799b87$4096$9587d36651f2984ec37bd178c99e9371032db29aa3c9a95f884d71314a2b3e19",
                    }),
                    headers: {
                        'Content-type': 'application/json; charset=UTF-8',
                    },
                })
                        .then((response) => response.json())
                        .then((json) => console.log(json))
                        .catch((err) => console.log(err.toString()));

            });

        });
    </script>

</html>
